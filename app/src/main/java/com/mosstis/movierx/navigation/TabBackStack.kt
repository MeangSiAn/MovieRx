package com.mosstis.movierx.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavKey

/**
 * 하단 탭마다 독립된 백스택을 유지한다. (Nav3 공식 recipe의 TopLevelBackStack 패턴)
 *
 * - 탭 루트 키 → 그 탭의 스택을 [stacks]에 보관하고, 마지막에 들어간 스택이 현재 탭이다.
 * - NavDisplay에는 모든 스택을 이어 붙인 [backStack]을 넘긴다. NavDisplay는 마지막 entry만 그리지만,
 *   나머지 탭 entry도 백스택에 남아 있으므로 ViewModel·saveable 상태(스크롤, 페이저 위치)가 유지된다.
 */
class TabBackStack(startKey: NavKey) {

    private val stacks = linkedMapOf(startKey to mutableListOf(startKey))

    /** 첫 탭(처방). 다른 탭 루트에서 뒤로가기를 누르면 여기로 돌아온다. */
    private var rootKey: NavKey = startKey

    /** NavDisplay에 넘길 리스트 (현재 탭 스택이 맨 뒤) */
    val backStack = mutableStateListOf(startKey)

    private val currentStack: MutableList<NavKey> get() = stacks.values.last()

    private fun sync() {
        backStack.clear()
        backStack.addAll(stacks.values.flatten())
    }

    /** 하단 탭 이동: 처음 가는 탭이면 새 스택, 가본 탭이면 그 스택을 그대로 맨 뒤로 옮긴다. */
    fun switchTab(tabKey: NavKey) {
        if (stacks.keys.last() == tabKey) return
        val stack = stacks.remove(tabKey) ?: mutableListOf(tabKey)
        stacks[tabKey] = stack
        sync()
    }

    /** 현재 탭 안에서 화면을 쌓는다 (상세 등). */
    fun add(key: NavKey) {
        // 같은 키가 백스택에 두 번 있으면 saveable 상태 키가 겹쳐 크래시가 나므로,
        // 다른 탭에 같은 화면(예: 같은 영화 상세)이 열려 있으면 그쪽을 닫는다. (탭 루트는 건드리지 않음)
        stacks.values.forEach { stack -> stack.removeAll { it == key && it != stack.first() } }
        currentStack.add(key)
        sync()
    }

    /**
     * 뒤로가기. 탭 안에 쌓인 화면이 있으면 pop, 탭 루트면 처방 탭으로 이동한다.
     * @return 처리했으면 true, 처방 탭 루트라 더 갈 곳이 없으면 false (앱 종료)
     */
    fun removeLast(): Boolean {
        val stack = currentStack
        return when {
            stack.size > 1 -> {
                stack.removeAt(stack.lastIndex)
                sync()
                true
            }
            stacks.keys.last() != rootKey -> {
                switchTab(rootKey)
                true
            }
            else -> false
        }
    }

    /** 이전 화면으로 돌아갈 수 없게 전부 지우고 [key] 하나로 시작한다. (Splash → OttSelect → Receipt 단방향 흐름) */
    fun replaceAll(key: NavKey) {
        stacks.clear()
        stacks[key] = mutableListOf(key)
        rootKey = key
        sync()
    }
}
