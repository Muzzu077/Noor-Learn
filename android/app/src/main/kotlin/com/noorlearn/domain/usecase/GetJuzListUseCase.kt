package com.noorlearn.domain.usecase

import com.noorlearn.domain.model.QuranJuz
import com.noorlearn.domain.repository.QuranRepository
import javax.inject.Inject

class GetJuzListUseCase @Inject constructor(
    private val quranRepository: QuranRepository
) {
    suspend operator fun invoke(): List<QuranJuz> {
        return quranRepository.getJuzList()
    }
}
