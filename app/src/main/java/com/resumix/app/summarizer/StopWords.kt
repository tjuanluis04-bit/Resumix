package com.resumix.app.summarizer

/**
 * Palabras vacías: no aportan al puntaje de una oración.
 * Base en español (con las formas de ser/estar/haber, muy comunes en
 * narrativa) y un set corto en inglés por si se pega texto en ese idioma.
 */
object StopWords {

    private val espanol = listOf(
        // artículos y preposiciones
        "el", "la", "los", "las", "un", "una", "unos", "unas", "lo", "al", "del",
        "a", "ante", "bajo", "con", "contra", "de", "desde", "durante", "en", "entre",
        "hacia", "hasta", "mediante", "para", "por", "según", "sin", "sobre", "tras",
        // conjunciones y relativos
        "y", "e", "o", "u", "ni", "pero", "mas", "sino", "porque", "pues", "como",
        "si", "aunque", "mientras", "cuando", "que", "quien", "quienes", "cual",
        "cuales", "donde", "cuyo", "cuya",
        // pronombres y demostrativos
        "yo", "tú", "tu", "usted", "ustedes", "él", "ella", "ello", "nosotros",
        "nosotras", "vosotros", "ellos", "ellas", "me", "te", "se", "nos", "os",
        "le", "les", "mi", "mis", "tus", "su", "sus", "nuestro", "nuestra",
        "nuestros", "nuestras", "esto", "eso", "aquello", "este", "esta", "estos",
        "estas", "ese", "esa", "esos", "esas", "aquel", "aquella", "aquellos",
        "aquellas", "conmigo", "contigo", "consigo",
        // adverbios y cuantificadores
        "no", "sí", "también", "tampoco", "ya", "aún", "todavía", "muy", "más",
        "menos", "poco", "mucho", "mucha", "muchos", "muchas", "bastante", "tan",
        "tanto", "así", "bien", "mal", "aquí", "ahí", "allí", "allá", "acá", "ahora",
        "antes", "después", "luego", "siempre", "nunca", "jamás", "entonces",
        "además", "incluso", "solo", "sólo", "casi", "todo", "toda", "todos", "todas",
        "otro", "otra", "otros", "otras", "mismo", "misma", "mismos", "mismas", "cada",
        "algo", "nada", "alguien", "nadie", "algún", "alguno", "alguna", "algunos",
        "algunas", "ningún", "ninguno", "ninguna", "varios", "varias", "qué", "quién",
        "cuál", "cómo", "cuándo", "dónde",
        // ser
        "ser", "soy", "eres", "es", "somos", "sois", "son", "era", "eras", "éramos",
        "erais", "eran", "fui", "fuiste", "fue", "fuimos", "fuisteis", "fueron", "sea",
        "seas", "seamos", "sean", "seré", "será", "serán", "sería", "serían", "sido",
        "siendo",
        // estar
        "estar", "estoy", "estás", "está", "estamos", "estáis", "están", "estaba",
        "estabas", "estábamos", "estaban", "estuve", "estuvo", "estuvieron", "esté",
        "estén", "estará", "estarán", "estaría", "estando", "estado",
        // haber
        "haber", "he", "has", "ha", "hemos", "han", "había", "habías", "habíamos",
        "habían", "hubo", "hubieron", "haya", "hayan", "habrá", "habría", "hay",
        "habido",
        // verbos muy frecuentes en narrativa
        "tener", "tengo", "tiene", "tienen", "tenía", "tenían", "tuvo", "hacer",
        "hace", "hizo", "hacía", "decir", "dijo", "dice", "dicen", "dijeron", "ir",
        "va", "van", "iba", "iban", "poder", "puede", "pueden", "podía", "ver", "vio",
        "veía", "dar", "dio", "dan"
    )

    private val ingles = listOf(
        "the", "a", "an", "and", "or", "but", "if", "then", "of", "to", "in", "on",
        "at", "by", "for", "with", "about", "as", "is", "was", "were", "are", "be",
        "been", "being", "that", "this", "these", "those", "it", "its", "he", "she",
        "they", "them", "his", "her", "their", "we", "you", "your", "not", "no",
        "had", "has", "have", "do", "does", "did", "from", "which", "who", "what"
    )

    val set: Set<String> = (espanol + ingles).toHashSet()
}
