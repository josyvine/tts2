package com.vineyard.Tts.app.ui.components

import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.vineyard.Tts.app.security.NativeBridge
import com.vineyard.Tts.app.ui.theme.StudioTheme

@Composable
fun AdMobBannerFooter(
    isMobileAdsReady: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ext = StudioTheme.colors
    val adUnitId = remember { NativeBridge.getAdMobBannerUnitId() }
    var adFailed by remember { mutableStateOf(false) }
    var hasRequestedLoad by remember { mutableStateOf(false) }
    var adViewRef by remember { mutableStateOf<AdView?>(null) }

    DisposableEffect(lifecycleOwner, adViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            val adView = adViewRef ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { adViewRef?.destroy() }
            adViewRef = null
        }
    }

    LaunchedEffect(isMobileAdsReady, adViewRef) {
        val banner = adViewRef ?: return@LaunchedEffect
        if (isMobileAdsReady && !hasRequestedLoad && !adFailed) {
            hasRequestedLoad = true
            runCatching {
                banner.loadAd(AdRequest.Builder().build())
            }.onFailure {
                adFailed = true
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("admob_banner_footer")
    ) {
        if (!adFailed) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 1.dp, color = ext.border)
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
                    val adSize = remember(context, widthDp) {
                        runCatching {
                            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
                        }.getOrDefault(AdSize.BANNER)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxWidth(),
                            factory = { ctx ->
                                val container = FrameLayout(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT
                                    )
                                }
                                runCatching {
                                    val banner = AdView(ctx).apply {
                                        setAdSize(adSize)
                                        this.adUnitId = adUnitId
                                        layoutParams = FrameLayout.LayoutParams(
                                            FrameLayout.LayoutParams.WRAP_CONTENT,
                                            FrameLayout.LayoutParams.WRAP_CONTENT,
                                            Gravity.CENTER
                                        )
                                        adListener = object : AdListener() {
                                            override fun onAdLoaded() {
                                                adFailed = false
                                            }

                                            override fun onAdFailedToLoad(error: LoadAdError) {
                                                adFailed = true
                                            }
                                        }
                                    }
                                    container.addView(banner)
                                    adViewRef = banner
                                    if (isMobileAdsReady && !hasRequestedLoad) {
                                        hasRequestedLoad = true
                                        banner.loadAd(AdRequest.Builder().build())
                                    }
                                }.onFailure {
                                    adFailed = true
                                }
                                container
                            }
                        )
                    }
                }
            }
        }
    }
}
