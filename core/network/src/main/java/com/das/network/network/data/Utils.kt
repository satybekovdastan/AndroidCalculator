package com.das.network.network.data


import com.google.gson.Gson

// https://github.com/herrbert74/FlickSlate/tree/room/app/src/main/java/com/zsoltbertalan/flickslate/shared


/**
 * [runCatching] version that handles all Throwable exceptions, and logs them.
 * Use it to save data for example, when return type is Unit.
 */
inline fun <V> runCatchingUnit(block: () -> V) = runCatching(block)

fun Long.timerFormat(): String {
    val minutes = this / 60
    val seconds = this % 60
    return "%02d:%02d".format(minutes, seconds)
}


/**
 * Parses json string
 * @param json string
 */
inline fun <reified T> fromJson(json: String?): T? = try {
    Gson().fromJson(json, T::class.java)
} catch (ex: Exception) {
    null
}

/**
 * Parses object to json string
 * @param obj
 */
inline fun <reified T> toJson(obj: T): String? = try {
    Gson().toJson(obj)
} catch (ex: Exception) {
    null
}
