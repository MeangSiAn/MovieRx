package com.mosstis.movierx.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.mosstis.movierx.feature.bookmark.BookmarkRoute
import com.mosstis.movierx.feature.detail.DetailRoute
import com.mosstis.movierx.feature.explore.ExploreRoute
import com.mosstis.movierx.feature.ottselect.OttSelectRoute
import com.mosstis.movierx.feature.receipt.ReceiptRoute
import com.mosstis.movierx.feature.search.SearchRoute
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
data object Search : NavKey

@Serializable
data object Bookmark : NavKey

@Serializable
data object Setting : NavKey

@Serializable
data class Detail(
    val mediaType : String, // movie / tv
    val itemId : Int
) : NavKey

/** 하단 탭 → 그 탭의 루트 화면 키 */
private fun MainTab.toKey(): NavKey = when (this) {
    MainTab.PRESCRIPTION -> Receipt
    MainTab.EXPLORE -> Explore
    MainTab.BOOKMARK -> Bookmark
    MainTab.SETTING -> Setting
}

@Composable
fun AppNavHost(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabBackStack = remember { TabBackStack(Splash) }

    NavDisplay(
        backStack = tabBackStack.backStack,
        modifier = modifier,
        // 처방 탭 루트에서 뒤로가기면 더 갈 곳이 없으므로 앱 종료
        onBack = { if (!tabBackStack.removeLast()) onExit() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Splash> {
                SplashRoute(
                    onNavigateToOttSelect = { tabBackStack.replaceAll(OttSelect) },
                    onNavigateToReceipt = { tabBackStack.replaceAll(Receipt) },
                    onExit = onExit,
                )
            }
            entry<OttSelect> {
                OttSelectRoute(
                    onNavigateToReceipt = { tabBackStack.replaceAll(Receipt) },
                    onExit = onExit,
                )
            }
            entry<Receipt> {
                MainTabLayout(
                    selectedTab = MainTab.PRESCRIPTION,
                    onTabClick = { tabBackStack.switchTab(it.toKey()) },
                ) {
                    ReceiptRoute(
                        onNavigateToDetail = { mediaType, itemId -> tabBackStack.add(Detail(mediaType, itemId)) }
                    )
                }
            }
            entry<Explore> {
                MainTabLayout(
                    selectedTab = MainTab.EXPLORE,
                    onTabClick = { tabBackStack.switchTab(it.toKey()) },
                ) {
                    ExploreRoute(
                        onNavigateToSearch = { tabBackStack.add(Search) }
                    )
                }
            }
            // 검색은 둘러보기 탭 스택에 쌓이므로 탭바를 유지하고, 다른 탭에 갔다 와도 검색어·결과가 그대로 남는다
            entry<Search> {
                MainTabLayout(
                    selectedTab = MainTab.EXPLORE,
                    onTabClick = { tabBackStack.switchTab(it.toKey()) },
                ) {
                    SearchRoute(
                        onBack = { tabBackStack.removeLast() },
                        onNavigateToDetail = { mediaType, itemId -> tabBackStack.add(Detail(mediaType, itemId)) }
                    )
                }
            }
            entry<Bookmark> {
                MainTabLayout(
                    selectedTab = MainTab.BOOKMARK,
                    onTabClick = { tabBackStack.switchTab(it.toKey()) },
                ) {
                    BookmarkRoute(
                        onNavigateToDetail = { mediaType, itemId -> tabBackStack.add(Detail(mediaType, itemId)) }
                    )
                }
            }
            entry<Setting> {
                MainTabLayout(
                    selectedTab = MainTab.SETTING,
                    onTabClick = { tabBackStack.switchTab(it.toKey()) },
                ) {
                    SettingRoute(
                        onNavigateToOttSelect = {
                            tabBackStack.add(OttSelect)
                        }
                    )
                }
            }
            entry<Detail> {
                DetailRoute(
                    mediaType = it.mediaType,
                    itemId = it.itemId,
                    onBack = { tabBackStack.removeLast() }
                )
            }
        },
    )
}
