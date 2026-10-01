package com.subha.lofo.data.network

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    // Replace these with your actual Supabase URL and Anon Key
    private const val SUPABASE_URL = "https://zlrafysinhaoposagfoy.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InpscmFmeXNpbmhhb3Bvc2FnZm95Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODk4MjU0NzgsImV4cCI6MjEwNTQwMTQ3OH0.9oMS_jL5cQskKe66I2U6vk68bASQTD4y8Dp546BOcXQ"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Postgrest)
        install(Realtime)
        install(Auth)
        install(Storage)
    }
}