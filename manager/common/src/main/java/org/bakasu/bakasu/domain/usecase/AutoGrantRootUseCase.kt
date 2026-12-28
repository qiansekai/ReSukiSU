package org.bakasu.bakasu.domain.usecase

import org.bakasu.bakasu.data.profile.AutoGrantRepository

class AutoGrantRootUseCase(private val repository: AutoGrantRepository) {
    suspend operator fun invoke() = repository.grantRoot()
}
