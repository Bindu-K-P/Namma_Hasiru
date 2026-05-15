package com.bindu.nammahasiru


import android.location.Geocoder
import java.util.Locale
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

private val ForestGreen = Color(0xFF1B5E20)
private val LeafGreen = Color(0xFF2E7D32)
private val LightGreen = Color(0xFFE8F5E9)
private val EarthBrown = Color(0xFF6D4C41)
private val SoftYellow = Color(0xFFFFF8E1)
private val DangerRed = Color(0xFFC62828)
private val WarningOrange = Color(0xFFF9A825)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val plantViewModel: PlantViewModel = viewModel()
                val plantList by plantViewModel.allPlants.collectAsState(initial = emptyList())

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(navController)
                    }

                    composable("addplant") {
                        AddPlantScreen(
                            navController = navController
                        ) { name, notes, latitude, longitude, locationName,bitmap ->
                            plantViewModel.addPlant(
                                name,
                                notes,
                                latitude,
                                longitude,
                                locationName,
                                bitmap
                            )
                            navController.navigate("viewplants")
                        }
                    }

                    composable("viewplants") {
                        ViewPlantsScreen(
                            navController = navController,
                            plants = plantList,
                            onStatusUpdate = { plant, status ->
                                plantViewModel.updateStatus(plant, status)
                            },
                            onOpenStatusUpdate = { plant ->
                                navController.navigate("statusupdate/${plant.id}")
                            }
                        )
                    }

                    composable(
                        route = "statusupdate/{plantId}",
                        arguments = listOf(
                            navArgument("plantId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->

                        val plantId = backStackEntry.arguments?.getLong("plantId")
                        val selectedPlant = plantList.find { it.id == plantId }

                        selectedPlant?.let { plant ->
                            StatusUpdateScreen(
                                plant = plant,
                                onSave = { status, bitmap ->
                                    plantViewModel.updateGrowthPhotoAndStatus(
                                        plant,
                                        status,
                                        bitmap
                                    )
                                    navController.navigate("viewplants")
                                }
                            )
                        }
                    }

                    composable("dashboard") {
                        DashboardScreen(plants = plantList)
                    }

                    composable("map") {
                        CommunityMapScreen(plants = plantList)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(45.dp))

        Box(
            modifier = Modifier
                .size(95.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(ForestGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🌱",
                fontSize = 48.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Namma Hasiru",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = "Track every sapling. Grow every tree.",
            fontSize = 15.sp,
            color = EarthBrown,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = ForestGreen
            ),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 5.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Bindu K P",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "USN: 1MV22ET008",
                    fontSize = 13.sp,
                    color = Color.White
                )

                Text(
                    text = "Electronics & Telecommunication",
                    fontSize = 13.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "© Dept. of ETE, Sir M Visvesvaraya Institute of Technology",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        HomeFeatureCard(
            title = "Add Plant",
            subtitle = "Capture photo, GPS and plant details",
            icon = "➕",
            onClick = { navController.navigate("addplant") }
        )

        HomeFeatureCard(
            title = "View Plants",
            subtitle = "Check your saved saplings and status",
            icon = "🌿",
            onClick = { navController.navigate("viewplants") }
        )

        HomeFeatureCard(
            title = "Survival Dashboard",
            subtitle = "View survival score and plant stats",
            icon = "📊",
            onClick = { navController.navigate("dashboard") }
        )

        HomeFeatureCard(
            title = "Tree Map",
            subtitle = "See all geo-tagged saplings on map",
            icon = "🗺️",
            onClick = { navController.navigate("map") }
        )

        Spacer(modifier = Modifier.height(10.dp))

//        Card(
//            modifier = Modifier.fillMaxWidth(),
//            colors = CardDefaults.cardColors(containerColor = SoftYellow),
//            shape = RoundedCornerShape(20.dp)
//        ) {
//            Column(modifier = Modifier.padding(18.dp)) {
//                Text(
//                    text = "🤖 GenAI Coming Soon",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = EarthBrown
//                )
//                Text(
//                    text = "Species identification, smart care tips and tree story generation.",
//                    fontSize = 14.sp,
//                    color = EarthBrown
//                )
//            }
//        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "© Dept. of ETE, Sir M Visvesvaraya Institute of Technology",
            fontSize = 12.sp,
            color = EarthBrown,
            textAlign = TextAlign.Center
        )
    }

}

@Composable
fun HomeFeatureCard(
    title: String,
    subtitle: String,
    icon: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = EarthBrown
                )
            }
        }
    }
}

@Composable
fun AddPlantScreen(
    navController: NavController,
    onSave: (
        String,
        String,
        Double,
        Double,
        String,
        Bitmap?
    ) -> Unit
) {
    var plantName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }
    var locationName by remember {
        mutableStateOf("")
    }

    val context = LocalContext.current
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fun updateLocationName(lat: Double, lng: Double) {

        try {

            val geocoder = Geocoder(
                context,
                Locale.getDefault()
            )

            val addresses =
                geocoder.getFromLocation(lat, lng, 1)

            if (!addresses.isNullOrEmpty()) {

                val address = addresses[0]

                locationName =
                    "${address.locality}, ${address.adminArea}"
            }

        } catch (e: Exception) {

            locationName = "Location captured"
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        imageBitmap = bitmap
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    latitude = it.latitude
                    longitude = it.longitude
                    updateLocationName(latitude, longitude)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(24.dp))
        ScreenHeader(
            title = "Add Plant",
            navController = navController
        )
        Text(
            text = "🌱 Register New Plant",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = "Capture photo, location and plant details.",
            fontSize = 14.sp,
            color = EarthBrown
        )



        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {

                OutlinedTextField(
                    value = plantName,
                    onValueChange = { plantName = it },
                    label = { Text("Plant Name / Species") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("📷 Take Plant Photo")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                location?.let {
                                    latitude = it.latitude
                                    longitude = it.longitude
                                    updateLocationName(latitude, longitude)
                                }
                            }
                        } else {
                            locationPermissionLauncher.launch(
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EarthBrown)
                ) {
                    Text("📍 Capture Location")
                }

                if (latitude != 0.0 && longitude != 0.0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "📍 $locationName",
                        fontSize = 14.sp,
                        color = LeafGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                imageBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Plant Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                Button(
                    onClick = {
                        onSave(
                            plantName,
                            notes,
                            latitude,
                            longitude,
                            locationName,
                            imageBitmap
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LeafGreen)
                ) {
                    Text("Save Plant")
                }

            }

        }
        Spacer(modifier = Modifier.weight(1f))

        AppFooter()
    }
}

@Composable
fun ViewPlantsScreen(
    navController: NavController,
    plants: List<PlantEntity>,
    onStatusUpdate: (PlantEntity, String) -> Unit,
    onOpenStatusUpdate: (PlantEntity) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(20.dp))
        ScreenHeader(
            title = "Saved Plants",
            navController = navController
        )

        Text(
            text = "🌿 Saved Plants",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = "${plants.size} saplings tracked locally",
            fontSize = 14.sp,
            color = EarthBrown
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (plants.isEmpty()) {
            EmptyStateMessage("No plants added yet. Start by registering your first sapling.")
        } else {
            LazyColumn {
                items(plants) { plant ->
                    PlantCard(
                        plant = plant,
                        onStatusUpdate = onStatusUpdate,
                        onOpenStatusUpdate = onOpenStatusUpdate
                    )
                }
            }
            Spacer(modifier = Modifier.height(30.dp))

            AppFooter()
        }

    }
}

@Composable
fun PlantCard(
    plant: PlantEntity,
    onStatusUpdate: (PlantEntity, String) -> Unit,
    onOpenStatusUpdate: (PlantEntity) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            plant.localImagePath?.let { imagePath ->
                AsyncImage(
                    model = imagePath,
                    contentDescription = "Plant Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            plant.growthImagePath?.let { imagePath ->

                Text(
                    text = "Growth Photo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(6.dp))

                AsyncImage(
                    model = imagePath,
                    contentDescription = "Growth Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🌱 ${plant.speciesName}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )

                    if (plant.notes.isNotBlank()) {
                        Text(
                            text = plant.notes,
                            fontSize = 14.sp,
                            color = EarthBrown
                        )
                    }
                }

                StatusChip(plant.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (plant.latitude != 0.0 && plant.longitude != 0.0) {
                Text(
                    text = "📍 ${plant.locationName}",
                    fontSize = 13.sp,
                    color = LeafGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row {
                SmallStatusButton("Alive", LeafGreen) {
                    onStatusUpdate(plant, "Alive")
                }

                Spacer(modifier = Modifier.width(6.dp))

                SmallStatusButton("Struggling", WarningOrange) {
                    onStatusUpdate(plant, "Struggling")
                }

                Spacer(modifier = Modifier.width(6.dp))

                SmallStatusButton("Dead", DangerRed) {
                    onStatusUpdate(plant, "Dead")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    onOpenStatusUpdate(plant)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("📸 Update Growth Photo")
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val color = when (status) {
        "Alive" -> LeafGreen
        "Struggling" -> WarningOrange
        "Dead" -> DangerRed
        else -> EarthBrown
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SmallStatusButton(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.height(38.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = PaddingValues(horizontal = 10.dp)
    ) {
        Text(text, fontSize = 11.sp)
    }
}

@Composable
fun StatusUpdateScreen(
    plant: PlantEntity,
    onSave: (String, Bitmap?) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(plant.status) }
    var growthBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        growthBitmap = bitmap
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "📸 Growth Update",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = "Compare the plant and update its survival status.",
            fontSize = 14.sp,
            color = EarthBrown
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text = "🌱 ${plant.speciesName}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Spacer(modifier = Modifier.height(14.dp))

                plant.localImagePath?.let { imagePath ->
                    Text(
                        text = "Original Photo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EarthBrown
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    AsyncImage(
                        model = imagePath,
                        contentDescription = "Original Plant Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Select Current Status",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = EarthBrown
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row {
                    SmallStatusButton("Alive", LeafGreen) {
                        selectedStatus = "Alive"
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    SmallStatusButton("Struggling", WarningOrange) {
                        selectedStatus = "Struggling"
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    SmallStatusButton("Dead", DangerRed) {
                        selectedStatus = "Dead"
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                StatusChip(selectedStatus)

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (hasPermission) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
                ) {
                    Text("Take Growth Photo")
                }

                Spacer(modifier = Modifier.height(16.dp))

                growthBitmap?.let {
                    Text(
                        text = "New Growth Photo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EarthBrown
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Growth Photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onSave(selectedStatus, growthBitmap)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = LeafGreen)
                ) {
                    Text("Save Update")
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(plants: List<PlantEntity>) {

    val totalPlants = plants.size
    val aliveCount = plants.count { it.status == "Alive" }
    val strugglingCount = plants.count { it.status == "Struggling" }
    val deadCount = plants.count { it.status == "Dead" }

    val survivalPercentage =
        if (totalPlants > 0) {
            (aliveCount * 100) / totalPlants
        } else {
            0
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "📊 Survival Dashboard",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        Text(
            text = "Real-time survival score from RoomDB",
            fontSize = 14.sp,
            color = EarthBrown
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = ForestGreen)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$survivalPercentage%",
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Survival Rate",
                    fontSize = 18.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = survivalPercentage / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        DashboardStatCard("Total Plants", totalPlants.toString(), "🌱", ForestGreen)
        DashboardStatCard("Alive", aliveCount.toString(), "✅", LeafGreen)
        DashboardStatCard("Struggling", strugglingCount.toString(), "⚠️", WarningOrange)
        DashboardStatCard("Dead", deadCount.toString(), "❌", DangerRed)
    }
}

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    icon: String,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    color = EarthBrown
                )

                Text(
                    text = value,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

@Composable
fun CommunityMapScreen(
    plants: List<PlantEntity>
) {
    val validPlants = plants.filter {
        it.latitude != 0.0 && it.longitude != 0.0
    }

    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(validPlants) {
        if (validPlants.isNotEmpty()) {
            val firstPlant = validPlants.first()

            cameraPositionState.move(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(
                        firstPlant.latitude,
                        firstPlant.longitude
                    ),
                    12f
                )
            )
        }
    }

    if (validPlants.isEmpty()) {
        EmptyStateMessage("No location-tagged plants found. Add a plant with GPS location first.")
    } else {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            validPlants.forEach { plant ->

                val markerColor = when (plant.status) {
                    "Alive" -> BitmapDescriptorFactory.HUE_GREEN
                    "Struggling" -> BitmapDescriptorFactory.HUE_YELLOW
                    else -> BitmapDescriptorFactory.HUE_RED
                }

                Marker(
                    state = MarkerState(
                        position = LatLng(
                            plant.latitude,
                            plant.longitude
                        )
                    ),
                    title = plant.speciesName,
                    snippet = "Status: ${plant.status}",
                    icon = BitmapDescriptorFactory.defaultMarker(markerColor)
                )
            }
        }
    }
}

@Composable
fun EmptyStateMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreen)
            .padding(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 18.sp,
            color = EarthBrown,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SyncStatusIndicator(status: SyncStatus) {
    val text = when (status) {
        SyncStatus.SYNCED -> "✓ Synced"
        SyncStatus.PENDING -> "Offline"
        SyncStatus.FAILED -> "Offline"
    }

    Text(
        text = text,
        fontSize = 12.sp,
        color = LeafGreen
    )
}

@Composable
fun ScreenHeader(
    title: String,
    navController: NavController
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("← Back")
        }

        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )

        TextButton(
            onClick = {
                navController.navigate("home") {
                    popUpTo("home") {
                        inclusive = false
                    }
                }
            }
        ) {
            Text("Home")
        }
    }
}

@Composable
fun AppFooter() {
    Text(
        text = "© Dept. of ETE, Sir M Visvesvaraya Institute of Technology",
        fontSize = 12.sp,
        color = EarthBrown,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}