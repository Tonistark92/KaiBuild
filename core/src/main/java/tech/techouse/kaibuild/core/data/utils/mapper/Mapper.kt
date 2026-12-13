package tech.techouse.kaibuild.core.data.utils.mapper



abstract class Mapper<DTO, DOMAIN, PARAM> {

    abstract fun dtoToDomain(model: DTO): DOMAIN

    open fun domainToDto(model: DOMAIN): DTO {
        throw NotImplementedError("domainToDto is not implemented")
    }
}