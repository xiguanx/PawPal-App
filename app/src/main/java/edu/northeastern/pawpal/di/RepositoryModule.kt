package edu.northeastern.pawpal.di

import edu.northeastern.pawpal.domain.repository.*
import edu.northeastern.pawpal.data.repository.*
import org.koin.dsl.module

val repositoryModule = module {
    // Bind interfaces to implementations
    single<IAuthRepository> { AuthRepositoryImpl(get()) }
    single<IUserRepository> { UserRepositoryImpl(get()) }
    single<IPetRepository> { PetRepositoryImpl(get()) }
    single<IAppointmentRepository> { AppointmentRepositoryImpl(get()) }
    single<IReviewRepository> { ReviewRepositoryImpl(get()) }
    single<INotificationRepository> { NotificationRepositoryImpl(get(), get()) }
}