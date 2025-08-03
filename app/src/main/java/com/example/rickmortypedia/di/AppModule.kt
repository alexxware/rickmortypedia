package com.example.rickmortypedia.di

import com.example.rickmortypedia.api.PersonajesApiInterface
import com.example.rickmortypedia.utils.Constants.BASE_URL
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)//para que cada vez que se requiera retrofit, se ocupe la misma intancia
object AppModule {

    @Provides
    @Singleton
    fun providerModuleRetrofit(): PersonajesApiInterface {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PersonajesApiInterface::class.java)//retorna la interfaz
    }
}