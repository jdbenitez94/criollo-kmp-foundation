package dev.jdbenitez94.criollo.kryptostore.serializers

import okio.FileSystem

internal actual val platformKryptostoreFileSystem: FileSystem? = FileSystem.SYSTEM

internal actual val kryptostoreUsesFileStorage: Boolean = true
