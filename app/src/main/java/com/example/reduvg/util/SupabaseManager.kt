package com.example.reduvg.util

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseManager {
    val client = createSupabaseClient(
        supabaseUrl = "https://zmpfdbnasdrefkjcomso.supabase.co",
        supabaseKey = "sb_publishable_XIAyZYEQm386Qdex7_3BKQ__rWsknRb"
    ) {
        install(Postgrest)
        install(Storage)
    }
}
