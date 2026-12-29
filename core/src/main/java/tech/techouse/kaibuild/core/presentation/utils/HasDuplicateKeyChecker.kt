package tech.techouse.kaibuild.core.presentation.utils



fun <T, K> List<T>.hasDuplicateKeys(
    keySelector: (T) -> K
): Boolean {
    return size != map(keySelector).distinct().size
}