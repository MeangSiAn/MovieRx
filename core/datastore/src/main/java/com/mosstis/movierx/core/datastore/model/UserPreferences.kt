package com.mosstis.movierx.core.datastore.model

data class UserPreferences(
    val selectedProvidersIds : Set<String> = emptySet(),
    val isOttSelectCompleted : Boolean = false,
)