package edu.northeastern.pawpal.ui.owner.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.GeoPoint
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.util.Resource
import edu.northeastern.pawpal.ui.common.components.LoadingScreen
import edu.northeastern.pawpal.ui.common.components.SitterCard
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSittersScreen(
    viewModel: SearchViewModel = koinViewModel(),
    onSitterClick: (String) -> Unit
) {
    val sittersState by viewModel.sittersState.collectAsState()
    val searchRadius by viewModel.searchRadius.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    // Default location (you should get this from user's actual location)
    val defaultLocation = remember { GeoPoint(42.5, -71.2) } // Example: Boston area

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Pet Sitters") },
                actions = {
                    IconButton(onClick = { showFilters = !showFilters }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filters")
                    }
                    IconButton(onClick = {
                        viewModel.searchSitters(defaultLocation)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Radius Slider
            if (showFilters) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Search Radius: ${searchRadius.toInt()} km",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Slider(
                            value = searchRadius.toFloat(),
                            onValueChange = {
                                viewModel.setSearchRadius(it.toDouble())
                            },
                            valueRange = 1f..50f,
                            steps = 48,
                            onValueChangeFinished = {
                                viewModel.searchSitters(defaultLocation)
                            }
                        )
                    }
                }
            }

            // Sitters List
            when (val state = sittersState) {
                is Resource.Loading -> {
                    LoadingScreen(message = "Searching nearby sitters...")
                }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        EmptySearchScreen(
                            onExpandSearch = {
                                viewModel.setSearchRadius(searchRadius + 10)
                                viewModel.searchSitters(defaultLocation)
                            }
                        )
                    } else {
                        SitterList(
                            sitters = state.data,
                            onSitterClick = onSitterClick
                        )
                    }
                }
                is Resource.Error -> {
                    ErrorSearchScreen(
                        message = state.message,
                        onRetry = { viewModel.searchSitters(defaultLocation) }
                    )
                }
                else -> {
                    WelcomeSearchScreen(
                        onStartSearch = {
                            viewModel.searchSitters(defaultLocation)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeSearchScreen(
    onStartSearch: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Find Pet Sitters Near You",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Discover trusted pet sitters in your area",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onStartSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Searching")
            }
        }
    }
}

@Composable
fun SitterList(
    sitters: List<User>,
    onSitterClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "${sitters.size} sitter${if (sitters.size != 1) "s" else ""} found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(sitters) { sitter ->
            SitterCard(
                sitter = sitter,
                onClick = { onSitterClick(sitter.id) }
            )
        }
    }
}

@Composable
fun EmptySearchScreen(onExpandSearch: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.SearchOff,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No sitters found",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try expanding your search radius",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onExpandSearch) {
                Text("Expand Search")
            }
        }
    }
}

@Composable
fun ErrorSearchScreen(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.Error,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}