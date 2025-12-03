package com.pip.transport.core.data

import com.pip.transport.core.data.repository.RouteRepositoryImpl
import com.pip.transport.core.data.repository.TicketRepositoryImpl
import com.pip.transport.core.data.repository.UserRepositoryImpl
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.TicketRepository
import com.pip.transport.core.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de Hilt para proveer implementaciones de repositorios
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    
    @Binds
    @Singleton
    abstract fun bindTicketRepository(
        ticketRepositoryImpl: TicketRepositoryImpl
    ): TicketRepository
    
    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository
    
    @Binds
    @Singleton
    abstract fun bindRouteRepository(
        routeRepositoryImpl: RouteRepositoryImpl
    ): RouteRepository
}
