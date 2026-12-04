package com.deepfine.data.di

import com.deepfine.data.repository.MainRepositoryImpl
import com.deepfine.data.repository.NfcRepositoryImpl
import com.deepfine.domain.repository.MainRepository
import com.deepfine.domain.repository.NfcRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
  @Binds
  abstract fun bindMainRepository(
    mainRepositoryImpl: MainRepositoryImpl,
  ): MainRepository

  @Binds
  abstract fun bindNfcRepository(
    nfcRepositoryImpl: NfcRepositoryImpl,
  ): NfcRepository
}
