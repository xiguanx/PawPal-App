package edu.northeastern.pawpal.di

import edu.northeastern.pawpal.ui.auth.LoginViewModel
import edu.northeastern.pawpal.ui.auth.RegisterViewModel
import edu.northeastern.pawpal.ui.owner.appointments.OwnerAppointmentsViewModel
import edu.northeastern.pawpal.ui.owner.booking.BookingViewModel
import edu.northeastern.pawpal.ui.owner.pet.PetViewModel
import edu.northeastern.pawpal.ui.owner.search.SearchViewModel
import edu.northeastern.pawpal.ui.sitter.dashboard.DashboardViewModel
import edu.northeastern.pawpal.ui.sitter.profile.SitterProfileViewModel
import edu.northeastern.pawpal.ui.sitter.requests.RequestsViewModel
import edu.northeastern.pawpal.ui.sitter.schedule.ScheduleViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    // ============================================================
    // Auth ViewModels
    // ============================================================
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get()) }

    // ============================================================
    // Owner ViewModels
    // ============================================================
    viewModel { PetViewModel(get(), get(), get()) }
    viewModel { SearchViewModel(get()) }
    viewModel { BookingViewModel(get(), get(), get(), get()) }
    viewModel { OwnerAppointmentsViewModel(get(), get()) }

    // ============================================================
    // Sitter ViewModels
    // ============================================================
    viewModel { DashboardViewModel(get()) }
    viewModel { RequestsViewModel(get(), get(), get()) }
    viewModel { ScheduleViewModel(get()) }
    viewModel { SitterProfileViewModel(get()) }
}