package tech.techouse.kaibuild.core.domain.repo.remote

import tech.techouse.kaibuild.core.domain.model.TokenRefreshResult


interface TokenRefreshRepository {
    fun refresh(): TokenRefreshResult
}