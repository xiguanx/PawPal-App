package edu.northeastern.pawpal.di

import edu.northeastern.pawpal.domain.usecase.auth.*
import edu.northeastern.pawpal.domain.usecase.user.*
import edu.northeastern.pawpal.domain.usecase.pet.*
import edu.northeastern.pawpal.domain.usecase.sitter.*
import edu.northeastern.pawpal.domain.usecase.appointment.*
import edu.northeastern.pawpal.domain.usecase.review.*
import org.koin.dsl.module

val useCaseModule = module {
    // ============================================================
    // Auth Use Cases
    // ============================================================
    factory { LoginUseCase(get(), get()) }
    factory { RegisterUseCase(get(), get()) }
    factory { LogoutUseCase(get()) }
    factory { ResetPasswordUseCase(get()) }
    factory { GetCurrentUserUseCase(get()) }

    // ============================================================
    // User Use Cases
    // ============================================================
    factory { GetUserProfileUseCase(get()) }
    factory { UpdateUserProfileUseCase(get()) }

    // ============================================================
    // Pet Use Cases
    // ============================================================
    factory { AddPetUseCase(get()) }
    factory { GetPetsUseCase(get()) }
    factory { GetPetUseCase(get()) }
    factory { UpdatePetUseCase(get()) }
    factory { DeletePetUseCase(get()) }

    // ============================================================
    // Sitter Use Cases
    // ============================================================
    factory { SearchSittersUseCase(get()) }
    factory { GetSitterDetailsUseCase(get()) }
    factory { UpdateSitterProfileUseCase(get()) }

    // ============================================================
    // Appointment Use Cases
    // ============================================================
    factory { CreateAppointmentUseCase(get()) }
    factory { GetAppointmentsUseCase(get()) }
    factory { GetAppointmentUseCase(get()) }
    factory { UpdateAppointmentStatusUseCase(get()) }
    factory { CancelAppointmentUseCase(get()) }
    factory { GetSitterPendingRequestsUseCase(get()) }

    // ============================================================
    // Review Use Cases
    // ============================================================
    factory { AddReviewUseCase(get()) }
    factory { GetReviewsUseCase(get()) }
    factory { GetReviewByAppointmentUseCase(get()) }
    factory { CanReviewAppointmentUseCase(get(), get()) }
}