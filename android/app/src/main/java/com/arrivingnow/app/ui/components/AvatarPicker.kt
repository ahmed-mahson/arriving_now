package com.arrivingnow.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arrivingnow.app.ui.theme.Velvet
import com.arrivingnow.app.ui.theme.WaterMist

private fun decodeBitmap(context: Context, uriString: String?): Bitmap? {
    if (uriString.isNullOrBlank()) return null
    return runCatching {
        context.contentResolver.openInputStream(Uri.parse(uriString))?.use { BitmapFactory.decodeStream(it) }
    }.getOrNull()
}

/** صورة من معرض الجهاز مع بديل عند عدم اختيار صورة. */
@Composable
fun UriImage(
    uriString: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallback: @Composable BoxScope.() -> Unit = {},
) {
    val context = LocalContext.current
    val bitmap = remember(uriString) { decodeBitmap(context, uriString) }
    Box(modifier, contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
        } else {
            fallback()
        }
    }
}

/** مربع اختيار صورة (للمتجر، الصنف، وغيرها). */
@Composable
fun ImagePickerBox(
    uriString: String?,
    onPicked: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "إضافة صورة",
    icon: ImageVector = AppIcons.add,
    shape: Shape = RoundedCornerShape(16.dp),
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) onPicked(uri.toString())
    }
    val bitmap = remember(uriString) { decodeBitmap(context, uriString) }
    Box(
        modifier
            .clip(shape)
            .background(WaterMist)
            .clickable { launcher.launch("image/*") },
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = label, tint = Velvet)
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = Velvet)
            }
        }
    }
}

@Composable
fun AvatarPicker(
    uriString: String?,
    fallback: ImageVector,
    onPicked: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    showButton: Boolean = true,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) onPicked(uri.toString())
    }
    val bitmap = remember(uriString) { decodeBitmap(context, uriString) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(WaterMist)
                .clickable { launcher.launch("image/*") },
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "صورة الحساب",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(fallback, contentDescription = "تغيير الصورة", tint = Velvet)
            }
        }
        if (showButton) {
            Spacer(Modifier.width(10.dp))
            GhostButton("تغيير الصورة", onClick = { launcher.launch("image/*") }, icon = AppIcons.edit)
        }
    }
}
