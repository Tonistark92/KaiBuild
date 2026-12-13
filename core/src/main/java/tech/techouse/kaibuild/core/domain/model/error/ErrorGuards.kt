package tech.techouse.kaibuild.core.domain.model.error


import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlin.coroutines.cancellation.CancellationException

inline fun <T> guard(wrap: (Throwable) -> AppException, block: () -> T): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: AppException) {
        throw e
    } catch (e: Exception) {
        throw wrap(e)
    }

inline fun <T> database(op: String, block: () -> T): T = guard({ AppException.Storage.Database(op, it) }, block)
inline fun <T> prefs(op: String, block: () -> T): T = guard({ AppException.Storage.Preferences(op, it) }, block)
inline fun <T> sensor(name: String, block: () -> T): T = guard({ AppException.Device.SensorFailure(name, it) }, block)

/** For Room/DataStore Flows: database { dao.observe() } only guards creating the flow, not its emissions. */
fun <T> Flow<T>.guarded(wrap: (Throwable) -> AppException): Flow<T> =
    catch { e -> throw (e as? AppException ?: wrap(e)) }   // catch never sees cancellation