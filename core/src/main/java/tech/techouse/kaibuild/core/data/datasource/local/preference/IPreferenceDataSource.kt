package tech.techouse.kaibuild.core.data.datasource.local.preference

import kotlinx.coroutines.flow.Flow

interface IPreferenceDataSource {
    suspend fun getValue(
        key: String,
        default: Any?,
    ): Flow<Any?>

    suspend fun setValue(
        key: String,
        value: Any?,
    )
}
