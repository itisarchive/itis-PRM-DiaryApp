package pl.edu.pja.kdudek.diaryapp.util

import android.net.Uri
import androidx.core.net.toUri
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.text.Charsets.UTF_8

fun Uri.encodeForRoute(): String = URLEncoder.encode(toString(), UTF_8.name())

fun String.decodeToUri(): Uri = URLDecoder.decode(this, UTF_8.name()).toUri()
