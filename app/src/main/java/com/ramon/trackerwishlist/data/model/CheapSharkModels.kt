package com.ramon.trackerwishlist.data.model

// Modelo de oferta devuelto por /deals de CheapShark
data class Deal(
    val dealID: String,
    val dealRating: String? = null,
    val gameID: String,
    val title: String,
    val salePrice: String,
    val normalPrice: String,
    val isOnSale: String? = null,
    val savings: String,
    val thumb: String,
    val steamRatingText: String? = null,
    val steamRatingPercent: String? = null
)

// Modelo de detalle de juego devuelto por /games?id={gameID}
data class GameDetailResponse(
    val info: GameInfo? = null,
    val cheapestPriceEver: CheapestPriceEver? = null,
    val deals: List<DealItemDetail>? = null
)

data class GameInfo(
    val title: String,
    val steamAppID: String? = null,
    val thumb: String
)

data class CheapestPriceEver(
    val price: String,
    val date: Long
)

data class DealItemDetail(
    val storeID: String,
    val dealID: String,
    val price: String,
    val retailPrice: String,
    val savings: String
)

// Modelo de tienda devuelto por /stores
data class Store(
    val storeID: String,
    val storeName: String,
    val isActive: Int
)
