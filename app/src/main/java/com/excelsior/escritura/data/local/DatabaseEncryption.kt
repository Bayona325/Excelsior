package com.excelsior.escritura.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import net.zetetic.database.sqlcipher.SQLiteDatabase
import java.io.File
import java.io.IOException
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal object DatabaseEncryption {
    private const val KEY_ALIAS = "excelsior_room_database_key_v1"
    private const val KEY_FILE = "excelsior-room-key.bin"
    private const val GCM_TAG_BITS = 128
    private const val IV_SIZE = 12
    private val sqliteHeader = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

    fun prepare(context: Context, databaseFile: File): ByteArray {
        System.loadLibrary("sqlcipher")
        val passphrase = loadOrCreatePassphrase(context)
        if (databaseFile.isFile && hasPlainSqliteHeader(databaseFile)) {
            encryptExistingDatabase(databaseFile, passphrase)
        }
        return passphrase
    }

    private fun loadOrCreatePassphrase(context: Context): ByteArray {
        val keyFile = File(context.noBackupFilesDir, KEY_FILE)
        val masterKey = getOrCreateMasterKey()
        if (keyFile.isFile) {
            val stored = keyFile.readBytes()
            if (stored.size <= 1 + IV_SIZE) throw IOException("La clave de la base local está dañada.")
            val iv = stored.copyOfRange(1, 1 + IV_SIZE)
            val encrypted = stored.copyOfRange(1 + IV_SIZE, stored.size)
            return Cipher.getInstance("AES/GCM/NoPadding").run {
                init(Cipher.DECRYPT_MODE, masterKey, GCMParameterSpec(GCM_TAG_BITS, iv))
                doFinal(encrypted)
            }
        }

        val passphrase = ByteArray(32).also(SecureRandom()::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, masterKey)
        val stored = byteArrayOf(1) + cipher.iv + cipher.doFinal(passphrase)
        keyFile.parentFile?.mkdirs()
        keyFile.writeBytes(stored)
        return passphrase
    }

    private fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun hasPlainSqliteHeader(file: File): Boolean {
        val header = ByteArray(sqliteHeader.size)
        file.inputStream().use { input ->
            if (input.read(header) != header.size) return false
        }
        return header.contentEquals(sqliteHeader)
    }

    private fun encryptExistingDatabase(databaseFile: File, passphrase: ByteArray) {
        val encryptedFile = File(databaseFile.parentFile, "${databaseFile.name}.encrypted-import")
        val plainBackup = File(databaseFile.parentFile, "${databaseFile.name}.plaintext-backup")
        encryptedFile.delete()
        plainBackup.delete()

        val source = SQLiteDatabase.openDatabase(
            databaseFile.absolutePath,
            byteArrayOf(),
            null,
            SQLiteDatabase.OPEN_READWRITE,
            null,
            null
        )
        try {
            val sourceVersion = source.version
            source.execSQL(
                "ATTACH DATABASE ? AS excelsior_encrypted KEY ?",
                arrayOf(encryptedFile.absolutePath, passphrase)
            )
            source.rawQuery("SELECT sqlcipher_export('excelsior_encrypted')", null).use { cursor ->
                if (!cursor.moveToFirst()) throw IOException("No se pudo cifrar la base de datos existente.")
            }
            source.execSQL("PRAGMA excelsior_encrypted.user_version = $sourceVersion")
            source.execSQL("DETACH DATABASE excelsior_encrypted")
        } finally {
            source.close()
        }

        verifyEncryptedDatabase(encryptedFile, passphrase)
        if (!databaseFile.renameTo(plainBackup)) {
            encryptedFile.delete()
            throw IOException("No se pudo preparar la conversión segura de la base local.")
        }
        if (!encryptedFile.renameTo(databaseFile)) {
            plainBackup.renameTo(databaseFile)
            encryptedFile.delete()
            throw IOException("No se pudo finalizar el cifrado; se conservó la base original.")
        }
        plainBackup.delete()
        File(databaseFile.path + "-wal").delete()
        File(databaseFile.path + "-shm").delete()
    }

    private fun verifyEncryptedDatabase(file: File, passphrase: ByteArray) {
        val database = SQLiteDatabase.openDatabase(
            file.absolutePath,
            passphrase,
            null,
            SQLiteDatabase.OPEN_READONLY,
            null,
            null
        )
        try {
            database.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                if (!cursor.moveToFirst() || cursor.getString(0) != "ok") {
                    throw IOException("La verificación del respaldo cifrado no pasó.")
                }
            }
        } finally {
            database.close()
        }
    }
}
