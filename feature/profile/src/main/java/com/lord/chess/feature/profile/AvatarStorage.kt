package com.lord.chess.feature.profile

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AvatarStorage @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val avatarFile: File
        get() = File(context.filesDir, "profile_avatar.jpg")

    fun saveFromUri(source: Uri): String {
        context.contentResolver.openInputStream(source)?.use { input ->
            avatarFile.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Не удалось прочитать изображение")
        return avatarFile.absolutePath
    }

    fun clear() {
        if (avatarFile.exists()) avatarFile.delete()
    }

    fun currentPath(): String? = avatarFile.takeIf { it.exists() }?.absolutePath
}
