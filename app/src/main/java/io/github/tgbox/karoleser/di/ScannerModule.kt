package io.github.tgbox.karoleser.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tgbox.karoleser.scanner.ContentQrImageReader
import io.github.tgbox.karoleser.scanner.QrImageReader

@Module
@InstallIn(SingletonComponent::class)
abstract class ScannerModule {

    @Binds
    abstract fun bindQrImageReader(reader: ContentQrImageReader): QrImageReader
}
