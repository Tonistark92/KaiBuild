package tech.techouse.kaibuild.core.domain.model.error

interface ErrorHandler {
    fun getError(throwable: Throwable, source: String?): AppException
}

interface ErrorReporter {
    fun report(error: AppException, source: String?)
}