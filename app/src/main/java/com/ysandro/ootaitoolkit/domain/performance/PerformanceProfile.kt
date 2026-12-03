package com.ysandro.ootaitoolkit.domain.performance

enum class PerformanceProfile(
    val title: String,
    val description: String,
    val guidance: String
) {
    PERFORMANCE(
        title = "Rendimiento",
        description = "Prioriza una experiencia estable y reduce la carga grafica.",
        guidance = "Empieza con la resolucion interna mas baja que se vea nitida y cambia un solo ajuste por prueba."
    ),
    BALANCED(
        title = "Equilibrado",
        description = "Busca un punto medio entre claridad visual y estabilidad.",
        guidance = "Usa este perfil como punto de partida y compara siempre la misma escena."
    ),
    VISUAL(
        title = "Visual",
        description = "Prioriza la calidad de imagen cuando el dispositivo mantiene estabilidad.",
        guidance = "Aumenta la resolucion gradualmente y vigila temperatura, tirones y cierres."
    )
}
