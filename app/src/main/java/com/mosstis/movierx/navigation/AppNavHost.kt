package com.mosstis.movierx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.mosstis.movierx.feature.bookmark.BookmarkRoute
import com.mosstis.movierx.feature.detail.DetailRoute
import com.mosstis.movierx.feature.explore.ExploreRoute
import com.mosstis.movierx.feature.ottselect.OttSelectRoute
import com.mosstis.movierx.feature.receipt.ReceiptRoute
import com.mosstis.movierx.feature.setting.SettingRoute
import com.mosstis.movierx.feature.splash.SplashRoute
import kotlinx.serialization.Serializable

@Serializable
data object Splash : NavKey

@Serializable
data object OttSelect : NavKey

@Serializable
data object Receipt : NavKey

@Serializable
data object Explore : NavKey

@Serializable
data object Bookmark : NavKey

@Serializable
data object Setting : NavKey

@Serializable
data class Detail(
    val mediaType : String, // movie / tv
    val itemId : Int
) : NavKey

/** 이전 화면으로 돌아갈 수 없게 백스택을 [key] 하나로 교체한다. (Splash → OttSelect → Receipt 단방향 흐름) */
private fun MutableList<NavKey>.replaceAll(key: NavKey) {
    clear()
    add(key)
}

/**
 * 하단 탭 이동. 처방(Receipt)을 루트로 두고 다른 탭은 그 위에 하나만 쌓는다.
 * 처방 화면을 백스택에 남겨 두어야 탭을 오가도 문진표/처방 결과(ViewModel 상태)가 유지되고,
 * 다른 탭에서 뒤로가기를 누르면 처방 탭으로 돌아온다.
 */
private fun MutableList<NavKey>.selectTab(tab: MainTab) {
    val key = when (tab) {
        MainTab.PRESCRIPTION -> Receipt
        MainTab.EXPLORE -> Explore
        MainTab.BOOKMARK -> Bookmark
        MainTab.SETTING -> Setting
    }
    if (lastOrNull() == key) return
    // 처방 루트만 남기고 위에 쌓인 탭/상세 화면을 걷어낸 뒤, 처방이 아니면 새 탭을 올린다.
    while (size > 1 && last() != Receipt) removeAt(lastIndex)
    if (key != Receipt) add(key)
}

@Composable
fun AppNavHost(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(Splash)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Splash> {
                SplashRoute(
                    onNavigateToOttSelect = { backStack.replaceAll(OttSelect) },
                    onNavigateToReceipt = { backStack.replaceAll(Receipt) },
                    onExit = onExit,
                )
            }
            entry<OttSelect> {
                OttSelectRoute(
                    onNavigateToReceipt = { backStack.replaceAll(Receipt) },
                    onExit = onExit,
                )
            }
            entry<Receipt> {
                MainTabLayout(
                    selectedTab = MainTab.PRESCRIPTION,
                    onTabClick = { backStack.selectTab(it) },
                ) {
                    ReceiptRoute(
                        onNavigateToDetail = { mediaType, itemId -> backStack.add(Detail(mediaType, itemId)) }
                    )
                }
            }
            entry<Explore> {
                MainTabLayout(
                    selectedTab = MainTab.EXPLORE,
                    onTabClick = { backStack.selectTab(it) },
                ) {
                    ExploreRoute()
                }
            }
            entry<Bookmark> {
                MainTabLayout(
                    selectedTab = MainTab.BOOKMARK,
                    onTabClick = { backStack.selectTab(it) },
                ) {
                    BookmarkRoute(
                        onNavigateToDetail = { mediaType, itemId -> backStack.add(Detail(mediaType, itemId)) }
                    )
                }
            }
            entry<Setting> {
                MainTabLayout(
                    selectedTab = MainTab.SETTING,
                    onTabClick = { backStack.selectTab(it) },
                ) {
                    SettingRoute(
                        onNavigateToOttSelect = {
                            backStack.add(OttSelect)
                        }
                    )
                }
            }
            entry<Detail> {
                DetailRoute(
                    mediaType = it.mediaType,
                    itemId = it.itemId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        },
    )
}
