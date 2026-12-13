package tech.techouse.kaibuild.core.data.utils.mapper

import tech.techouse.kaibuild.core.data.model.base.OperationResponseDto
import tech.techouse.kaibuild.core.data.model.base.OperationResult
import javax.inject.Qualifier


@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OperationMapperQualifier

class OperationMapper : Mapper<OperationResponseDto, OperationResult, Unit>() {

    override fun dtoToDomain(model: OperationResponseDto): OperationResult {
        return OperationResult(
            success = model.success == true,
            message = model.message,
            statusCode = model.statusCode,
        )
    }
}