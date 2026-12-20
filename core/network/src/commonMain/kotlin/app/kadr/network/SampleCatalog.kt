package app.kadr.network

import app.kadr.domain.*

/** Only selected at startup when the build has no key. Live API failures remain visible. */
class SampleCatalog : Catalog {
    private val movies = listOf(
        film(258687, "Интерстеллар", "Interstellar", 2014, 8.6, "фантастика", "Экипаж отправляется за пределы Солнечной системы в поисках нового дома для человечества."),
        film(522, "Бойцовский клуб", "Fight Club", 1999, 8.7, "драма", "Знакомство в самолёте меняет будни офисного сотрудника, страдающего бессонницей."),
        film(447301, "Начало", "Inception", 2010, 8.7, "фантастика", "Группе специалистов по чужим снам поручают внедрить идею в сознание наследника."),
        film(535341, "1+1", "Intouchables", 2011, 8.8, "комедия", "Парижский аристократ нанимает помощника, который совершенно иначе смотрит на жизнь."),
        film(326, "Побег из Шоушенка", "The Shawshank Redemption", 1994, 9.1, "драма", "Банкир Энди оказывается в тюрьме и годами готовит путь на свободу."),
        film(301, "Матрица", "The Matrix", 1999, 8.5, "фантастика", "Программист Нео выясняет, что у привычного мира есть другая сторона."),
        film(2360, "Король Лев", "The Lion King", 1994, 8.8, "мультфильм", "Симба возвращается в родные края, чтобы занять место отца."),
        film(435, "Зелёная миля", "The Green Mile", 1999, 9.1, "драма", "Надзиратель знакомится с заключённым, который умеет исцелять людей."),
        film(448, "Форрест Гамп", "Forrest Gump", 1994, 8.9, "драма", "На автобусной остановке Форрест рассказывает незнакомцам историю своей жизни."),
        film(3498, "Властелин колец: Братство Кольца", "The Fellowship of the Ring", 2001, 8.6, "фэнтези", "Фродо и его товарищи отправляются в Мордор."),
        film(342, "Криминальное чтиво", "Pulp Fiction", 1994, 8.6, "криминал", "Несколько историй пересекаются в Лос-Анджелесе."),
        film(462682, "Волк с Уолл-стрит", "The Wolf of Wall Street", 2013, 8.0, "биография", "Молодой брокер создаёт компанию и быстро теряет чувство меры."),
        film(397667, "Остров проклятых", "Shutter Island", 2009, 8.5, "триллер", "Два маршала расследуют исчезновение пациентки островной клиники."),
        film(251733, "Аватар", "Avatar", 2009, 8.0, "фантастика", "Бывший морпех получает задание на далёкой Пандоре."),
        film(312, "Леон", "Léon", 1994, 8.7, "драма", "Леон даёт приют соседке Матильде после гибели её семьи."),
        film(258688, "Тёмный рыцарь", "The Dark Knight", 2008, 8.5, "боевик", "В Готэме появляется преступник, который меняет правила игры."),
    )

    override suspend fun page(number: Int, collection: CollectionType, search: String): Page {
        val matches = movies.filter {
            it.title.contains(search, true) || it.original.orEmpty().contains(search, true)
        }
        val ordered = if (collection == CollectionType.TOP) matches.sortedByDescending { it.rating } else matches
        return Page(ordered.drop((number - 1) * 8).take(8), number * 8 < ordered.size)
    }

    override suspend fun details(id: Int) = movies.first { it.id == id }

    private fun film(id: Int, name: String, original: String, year: Int, rating: Double,
                     genre: String, summary: String) = Movie(
        id, name, original, year, rating,
        "https://kinopoiskapiunofficial.tech/images/posters/kp_small/$id.jpg",
        genres = genre, description = summary,
    )
}
