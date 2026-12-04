package com.deepfine.nfc.di

import com.deepfine.nfc.datasource.NfcDataSource
import com.deepfine.nfc.datasource.NfcDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class NfcDataSourceModule {
  @Binds
  abstract fun bindNfcDataSource(
    nfcDataSourceImpl: NfcDataSourceImpl,
  ): NfcDataSource
}
