package com.example.ternakku.uicontroller.route

object DestinasiLogin {
    const val route = "login"
}

object DestinasiRegister {
    const val route = "register"
}

object DestinasiDaftarHewan {
    const val route = "daftar_hewan"
}

object DestinasiTambahHewan {
    const val route = "tambah_hewan"
}

object DestinasiDetailHewan {
    const val route = "detail_hewan"
    const val ID_HEWAN = "idHewan"
    const val routeWithArgs = "$route/{$ID_HEWAN}"

    fun createRoute(id: Int): String = "$route/$id"
}

object DestinasiEditHewan {
    const val route = "edit_hewan"
    const val ID_HEWAN = "idHewan"
    const val routeWithArgs = "$route/{$ID_HEWAN}"

    fun createRoute(id: Int): String = "$route/$id"
}
