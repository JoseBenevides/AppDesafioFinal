package br.unisanta.appdesafio.model

data class Pedido(
    var id: String? = null,
    var descricao: String? = null,
    var status: String? = "Pendente"
)
