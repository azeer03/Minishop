package com.example.minishop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions

val Blue = Color(0xFF2358DB)
val Bg = Color(0xFFF3F4F6)
val Red = Color(0xFFD32F2F)

data class Product(val id: Int, var name: String, var price: Int, var stock: Int,
                   var category: String, var emoji: String, var desc: String = "", var img: Any? = null)
data class Notif(val title: String, val body: String, val time: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Blue)) { App() } }
    }
}

@Composable
fun App() {
    val products = remember {
        mutableStateListOf(
            Product(1, "Casque audio", 120, 2, "Audio", "🎧", "Casque sans fil à réduction de bruit, coussinets confortables, autonomie longue durée.", R.drawable.headphones),
            Product(2, "Souris gamer", 45, 10, "Accessoires", "🖱️", "Souris ergonomique haute précision avec éclairage RGB."),
            Product(3, "Manette de jeu", 80, 6, "Gaming", "🎮", "Manette sans fil compatible PC et consoles."),
            Product(4, "Clavier mécanique", 95, 7, "Accessoires", "⌨️", "Clavier mécanique rétroéclairé, switches silencieux.")
        )
    }
    val cart = remember { mutableStateMapOf(1 to 1, 3 to 2) }
    val notifs = remember {
        listOf(
            Notif("Commande confirmée", "Votre commande #1042 est en préparation.", "Il y a 5 min"),
            Notif("Stock bas", "Casque audio : il reste 2 articles.", "Il y a 1 h"),
            Notif("Promotion", "-20 % sur la catégorie Gaming ce week-end.", "Hier")
        )
    }
    var tab by remember { mutableStateOf(0) }
    var detailId by remember { mutableStateOf<Int?>(null) }
    var formOpen by remember { mutableStateOf(false) }
    var editId by remember { mutableStateOf<Int?>(null) }
    val cartCount = cart.values.sum()

    fun addToCart(p: Product) { cart[p.id] = (cart[p.id] ?: 0) + 1 }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val items = listOf("Boutique" to Icons.Outlined.Home, "Panier" to Icons.Outlined.ShoppingCart,
                    "Alertes" to Icons.Outlined.Notifications, "Gestion" to Icons.Filled.Menu)
                items.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == i && detailId == null && !formOpen || (tab == i && formOpen && i == 3),
                        onClick = { tab = i; detailId = null; formOpen = false },
                        icon = { Icon(icon, label) }, label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Blue, selectedTextColor = Blue, indicatorColor = Color.Transparent)
                    )
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize().padding(horizontal = 16.dp)) {
            val d = products.find { it.id == detailId }
            when {
                formOpen -> FormScreen(products, editId) { formOpen = false; editId = null }
                d != null -> DetailScreen(d, cartCount, notifs.size, onBack = { detailId = null }) {
                    addToCart(d); detailId = null; tab = 1
                }
                tab == 0 -> ShopScreen(products, cartCount, notifs.size, { detailId = it.id }, ::addToCart)
                tab == 1 -> CartScreen(products, cart, cartCount, notifs.size)
                tab == 2 -> AlertsScreen(notifs, cartCount)
                else -> ManageScreen(products, notifs.size,
                    onEdit = { editId = it.id; formOpen = true },
                    onDelete = { products.remove(it); cart.remove(it.id) },
                    onAdd = { editId = null; formOpen = true })
            }
        }
    }
}

@Composable
fun Header(title: String, bell: Int, cartN: Int? = null, onBack: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Retour") }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        BadgeIcon(Icons.Outlined.Notifications, bell)
        if (cartN != null) { Spacer(Modifier.width(8.dp)); BadgeIcon(Icons.Outlined.ShoppingCart, cartN) }
    }
}

@Composable
fun BadgeIcon(icon: ImageVector, n: Int) {
    Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.Gray)
        if (n > 0) Box(Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Red),
            contentAlignment = Alignment.Center) { Text("$n", color = Color.White, fontSize = 10.sp) }
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Color.White).padding(12.dp), content = content)

@Composable
fun ProductImage(p: Product, modifier: Modifier, emojiSize: Int) = Box(
    modifier.clip(RoundedCornerShape(10.dp)).background(Color.White), contentAlignment = Alignment.Center
) {
    if (p.img != null) AsyncImage(p.img, p.name, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    else Text(p.emoji, fontSize = emojiSize.sp)
}

@Composable
fun Thumb(p: Product, size: Int) = ProductImage(p, Modifier.size(size.dp), size / 2)

@Composable
fun BlueButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    Button(onClick, modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text(text, fontWeight = FontWeight.Bold) }

// ---------- 1. Boutique ----------
@Composable
fun ShopScreen(products: List<Product>, cartN: Int, bell: Int, onOpen: (Product) -> Unit, onAdd: (Product) -> Unit) {
    var q by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Tout") }
    Column {
        Header("Mini-Shop", bell, cartN)
        OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), placeholder = { Text("Rechercher un article") },
            singleLine = true, shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent))
        Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("Tout") + products.map { it.category }.filter { it.isNotBlank() }.distinct()).forEach {
                FilterChip(cat == it, { cat = it }, label = { Text(it) }, shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Blue,
                        selectedLabelColor = Color.White, containerColor = Color.White))
            }
        }
        val list = products.filter { (cat == "Tout" || it.category == cat) && it.name.contains(q, true) }
        LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list) { p ->
                Card(Modifier.clickable { onOpen(p) }) {
                    ProductImage(p, Modifier.fillMaxWidth().height(90.dp), 48)
                    Spacer(Modifier.height(8.dp))
                    Text(p.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${p.price} DT", color = Blue, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton({ onAdd(p) }, Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Blue)) {
                            Icon(Icons.Filled.Add, "Ajouter", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ---------- 2. Panier ----------
@Composable
fun CartScreen(products: List<Product>, cart: MutableMap<Int, Int>, cartN: Int, bell: Int) {
    val lines = products.filter { cart.containsKey(it.id) }
    val sub = lines.sumOf { it.price * (cart[it.id] ?: 0) }
    val ship = if (lines.isEmpty()) 0 else 7
    Column(Modifier.fillMaxSize()) {
        Header("Mon panier", bell, cartN)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(lines) { p ->
                val n = cart[p.id] ?: 0
                Card {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Thumb(p, 56); Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.SemiBold)
                            Text("${p.price * n} DT", color = Blue, fontWeight = FontWeight.Bold)
                        }
                        RoundBtn(Icons.Filled.Remove) { if (n <= 1) cart.remove(p.id) else cart[p.id] = n - 1 }
                        Text("$n", Modifier.padding(horizontal = 10.dp), fontWeight = FontWeight.Bold)
                        RoundBtn(Icons.Filled.Add) { cart[p.id] = n + 1 }
                    }
                }
            }
            item {
                Card {
                    Row { Text("Sous-total", Modifier.weight(1f)); Text("$sub DT") }
                    Row { Text("Livraison", Modifier.weight(1f)); Text("$ship DT") }
                    Row {
                        Text("Total", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${sub + ship} DT", color = Blue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
        BlueButton("Commander", Modifier.padding(vertical = 12.dp)) { cart.clear() }
    }
}

@Composable
fun RoundBtn(icon: ImageVector, onClick: () -> Unit) =
    IconButton(onClick, Modifier.size(34.dp).clip(CircleShape).background(Bg)) { Icon(icon, null, Modifier.size(18.dp)) }

// ---------- 3. Notifications ----------
@Composable
fun AlertsScreen(notifs: List<Notif>, cartN: Int) {
    Column {
        Header("Notifications", notifs.size, cartN)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notifs) { n ->
                Card {
                    Row {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE3EAFB)),
                            contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Notifications, null, tint = Blue) }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(n.title, fontWeight = FontWeight.SemiBold)
                            Text(n.body, fontSize = 13.sp)
                            Text(n.time, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// ---------- 4. Détail ----------
@Composable
fun DetailScreen(p: Product, cartN: Int, bell: Int, onBack: () -> Unit, onAdd: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("Détail", bell, null, onBack)
        ProductImage(p, Modifier.fillMaxWidth().height(240.dp), 120)
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(p.name, Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("${p.price} DT", color = Blue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        if (p.stock <= 3) Text("Stock bas : ${p.stock} restants", color = Red, fontSize = 12.sp,
            modifier = Modifier.padding(vertical = 8.dp).clip(CircleShape)
                .background(Color(0xFFFDE2E2)).padding(horizontal = 12.dp, vertical = 4.dp))
        Text(p.desc, Modifier.padding(top = 8.dp), color = Color.DarkGray)
        Spacer(Modifier.weight(1f))
        BlueButton("Ajouter au panier", Modifier.padding(vertical = 12.dp), onAdd)
    }
}

// ---------- 5. Gestion ----------
@Composable
fun ManageScreen(products: List<Product>, bell: Int, onEdit: (Product) -> Unit,
                 onDelete: (Product) -> Unit, onAdd: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("Gestion des articles", bell)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(products) { p ->
                Card {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Thumb(p, 48); Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.SemiBold)
                            Text("Stock : ${p.stock}", fontSize = 12.sp, color = if (p.stock <= 3) Red else Color.Gray)
                        }
                        IconButton({ onEdit(p) }) { Icon(Icons.Outlined.Edit, "Modifier", tint = Color.Gray) }
                        IconButton({ onDelete(p) }) { Icon(Icons.Outlined.Delete, "Supprimer", tint = Red) }
                    }
                }
            }
        }
        BlueButton("+ Ajouter un article", Modifier.padding(vertical = 12.dp), onAdd)
    }
}

// ---------- 6. Nouvel article / Modifier ----------
@Composable
fun FormScreen(products: MutableList<Product>, editId: Int?, onClose: () -> Unit) {
    val ex = products.find { it.id == editId }
    var name by remember { mutableStateOf(ex?.name ?: "") }
    var price by remember { mutableStateOf(ex?.price?.toString() ?: "") }
    var stock by remember { mutableStateOf(ex?.stock?.toString() ?: "") }
    var cat by remember { mutableStateOf(ex?.category ?: "") }
    var desc by remember { mutableStateOf(ex?.desc ?: "") }
    var photo by remember { mutableStateOf(ex?.img) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photo = uri
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header(if (ex == null) "Nouvel article" else "Modifier l'article", 0, null, onClose)
        Box(
            Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(14.dp)).background(Color.White)
                .border(1.dp, Color.Gray, RoundedCornerShape(14.dp))
                .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) AsyncImage(photo, "Photo", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            else Text("Ajouter une photo", color = Color.Gray)
        }
        if (photo != null) Row {
            TextButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("Changer la photo") }
            TextButton({ photo = null }) { Text("Supprimer la photo", color = Red) }
        }
        Field("Nom", name) { name = it }
        Field("Prix (DT)", price, true) { price = it }
        Field("Stock", stock, true) { stock = it }
        Field("Catégorie (Audio, Gaming...)", cat) { cat = it }
        Field("Description", desc) { desc = it }
        Row(Modifier.padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClose, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE3E6EC), contentColor = Color.Black)) { Text("Annuler") }
            Button({
                val pr = price.toIntOrNull() ?: 0; val st = stock.toIntOrNull() ?: 0
                if (name.isNotBlank()) {
                    if (ex != null) {
                        val i = products.indexOf(ex)
                        products[i] = ex.copy(name = name, price = pr, stock = st, category = cat, desc = desc, img = photo)
                    } else products.add(Product((products.maxOfOrNull { it.id } ?: 0) + 1, name, pr, st, cat, "📦", desc, photo))
                    onClose()
                }
            }, Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text("Enregistrer") }
        }
    }
}

@Composable
fun Field(label: String, value: String, number: Boolean = false, onChange: (String) -> Unit) {
    Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
    OutlinedTextField(value, onChange, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White, focusedContainerColor = Color.White))
}
