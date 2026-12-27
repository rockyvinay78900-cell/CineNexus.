package com.example.data.catalog

import com.example.data.model.CastCredit
import com.example.data.model.Movie
import com.example.data.model.Person
import com.example.data.model.PosterTheme
import com.example.data.model.ReviewItem
import com.example.data.model.StudioInfo
import com.example.data.model.VideoTrailer
import com.example.data.model.WatchProvider
import com.example.data.model.WatchProvidersResult

object CuratedCatalogData {

    val castDirectory: List<Person> = listOf(
        // Directors
        Person("d-rajamouli", null, "S. S. Rajamouli", "Director", "Indian", "Visionary Telugu filmmaker behind Baahubali, RRR, and Varanasi."),
        Person("d-nagashwin", null, "Nag Ashwin", "Director", "Indian", "Telugu director known for Mahanati and the sci-fi epic Kalki 2898 AD."),
        Person("d-hirani", null, "Rajkumar Hirani", "Director", "Indian", "Acclaimed Hindi filmmaker celebrated for 3 Idiots, PK, and Munna Bhai M.B.B.S."),
        Person("d-ntiwari", null, "Nitesh Tiwari", "Director", "Indian", "Indian director of Dangal, Chhichhore, and the Ramayana duology."),
        Person("d-lokesh", null, "Lokesh Kanagaraj", "Director", "Indian", "Tamil action auteur and creator of the Lokesh Cinematic Universe."),
        Person("d-pneel", null, "Prashanth Neel", "Director", "Indian", "Kannada and Telugu filmmaker known for the K.G.F franchise and Salaar."),
        Person("d-chidambaram", null, "Chidambaram", "Director", "Indian", "Malayalam filmmaker acclaimed for Jan.E.Man and Manjummel Boys."),
        Person("d-whedon", null, "Joss Whedon", "Director", "American", "Writer-director of the first two Avengers films."),
        Person("d-russos", null, "Anthony & Joe Russo", "Director", "American", "Directing duo behind Infinity War, Endgame, Doomsday, and Secret Wars."),
        Person("d-nolan", null, "Christopher Nolan", "Director", "British-American", "Academy Award-winning director of Oppenheimer, Interstellar, and The Odyssey."),
        Person("d-cretton", null, "Destin Daniel Cretton", "Director", "American", "Director of Shang-Chi and Spider-Man: Brand New Day."),
        Person("d-adhar", null, "Aditya Dhar", "Director", "Indian", "National Award-winning director of Uri and the Dhurandhar saga."),
        Person("d-nelson", null, "Nelson Dilipkumar", "Director", "Indian", "Tamil director known for dark-comic action hits like Jailer and Jailer 2."),
        Person("d-buchibabu", null, "Buchi Babu Sana", "Director", "Indian", "Telugu writer-director of Uppena and Peddi."),
        Person("d-villeneuve", null, "Denis Villeneuve", "Director", "Canadian", "Acclaimed filmmaker behind Arrival, Blade Runner 2049, and the Dune trilogy."),
        Person("d-mreeves", null, "Matt Reeves", "Director", "American", "Filmmaker behind The Batman Crime Saga and Dawn of the Planet of the Apes."),
        Person("d-bong", null, "Bong Joon-ho", "Director", "South Korean", "Oscar-winning South Korean auteur of Parasite and Memories of Murder."),
        Person("d-miyazaki", null, "Hayao Miyazaki", "Director", "Japanese", "Co-founder of Studio Ghibli and master of hand-drawn animation."),
        Person("d-coppola", null, "Francis Ford Coppola", "Director", "American", "Legendary filmmaker behind The Godfather trilogy and Apocalypse Now."),
        Person("d-jeunet", null, "Jean-Pierre Jeunet", "Director", "French", "French director celebrated for the whimsical visual style of Amélie."),
        Person("d-tornatore", null, "Giuseppe Tornatore", "Director", "Italian", "Oscar-winning Italian director of Cinema Paradiso."),

        // Producers
        Person("pr-feige", null, "Kevin Feige", "Producer", "American", "President of Marvel Studios and architect of the Marvel Cinematic Universe."),
        Person("pr-danayya", null, "D. V. V. Danayya", "Producer", "Indian", "Founder of DVV Entertainment and producer of RRR."),
        Person("pr-aswini", null, "C. Aswani Dutt", "Producer", "Indian", "Veteran Telugu producer and founder of Vyjayanthi Movies."),
        Person("pr-emma", null, "Emma Thomas", "Producer", "British", "Oscar-winning co-founder of Syncopy and producer of Christopher Nolan's films."),

        // Cast
        Person("p-ntr", null, "N. T. Rama Rao Jr.", "Actor", "Indian", "Telugu superstar acclaimed for his commanding screen presence in RRR."),
        Person("p-ramcharan", null, "Ram Charan", "Actor", "Indian", "Leading Telugu star of RRR, Rangasthalam, and Peddi."),
        Person("p-aliabhatt", null, "Alia Bhatt", "Actor", "Indian", "National Award-winning actress across Hindi and Telugu cinema."),
        Person("p-prabhas", null, "Prabhas", "Actor", "Indian", "Pan-Indian star of the Baahubali saga and Kalki 2898 AD."),
        Person("p-rana", null, "Rana Daggubati", "Actor", "Indian", "Multilingual actor and producer famous as Bhallaladeva in Baahubali."),
        Person("p-anushka", null, "Anushka Shetty", "Actor", "Indian", "Acclaimed South Indian star celebrated for Arundhati and Baahubali."),
        Person("p-amitabh", null, "Amitabh Bachchan", "Actor", "Indian", "Icon of Indian cinema with a career spanning over five decades."),
        Person("p-deepika", null, "Deepika Padukone", "Actor", "Indian", "One of India's top stars across Hindi and pan-Indian blockbusters."),
        Person("p-aamir", null, "Aamir Khan", "Actor", "Indian", "Renowned actor-producer behind 3 Idiots, Dangal, and Lagaan."),
        Person("p-madhavan", null, "R. Madhavan", "Actor", "Indian", "Versatile actor across Tamil and Hindi cinema."),
        Person("p-sharman", null, "Sharman Joshi", "Actor", "Indian", "Acclaimed Hindi film and theatre actor known for 3 Idiots."),
        Person("p-fatima", null, "Fatima Sana Shaikh", "Actor", "Indian", "Indian actress who broke out as Geeta Phogat in Dangal."),
        Person("p-sanya", null, "Sanya Malhotra", "Actor", "Indian", "Versatile Bollywood actress known for Dangal and Kathal."),
        Person("p-kamal", null, "Kamal Haasan", "Actor", "Indian", "Legendary polymath of Indian cinema celebrated for Nayakan and Vikram."),
        Person("p-vsethupathi", null, "Vijay Sethupathi", "Actor", "Indian", "National Award-winning Tamil actor acclaimed for intense character roles."),
        Person("p-fahadh", null, "Fahadh Faasil", "Actor", "Indian", "Powerhouse Malayalam and pan-Indian performer."),
        Person("p-yash", null, "Yash", "Actor", "Indian", "Kannada superstar of K.G.F and Ravana in Ramayana."),
        Person("p-sanjaydutt", null, "Sanjay Dutt", "Actor", "Indian", "Veteran Hindi actor starring in K.G.F 2 and Dhurandhar: The Revenge."),
        Person("p-srinidhi", null, "Srinidhi Shetty", "Actor", "Indian", "Actress who debuted to nationwide fame in the K.G.F series."),
        Person("p-soubin", null, "Soubin Shahir", "Actor", "Indian", "Malayalam actor-director acclaimed for Kumbalangi Nights and Manjummel Boys."),
        Person("p-sreenath", null, "Sreenath Bhasi", "Actor", "Indian", "Malayalam actor known for grounded performances in survival dramas."),
        Person("p-balu", null, "Balu Varghese", "Actor", "Indian", "Malayalam actor noted for his comedic timing and ensemble roles."),
        Person("p-rdj", null, "Robert Downey Jr.", "Actor", "American", "Oscar-winning star who defined Iron Man and returns to the MCU as Doctor Doom."),
        Person("p-cevans", null, "Chris Evans", "Actor", "American", "Star known worldwide for portraying Steve Rogers in the Avengers saga."),
        Person("p-sjohansson", null, "Scarlett Johansson", "Actor", "American", "Two-time Oscar nominee and founding Avenger Natasha Romanoff."),
        Person("p-chemsworth", null, "Chris Hemsworth", "Actor", "Australian", "Australian star best known as Thor in the Marvel Cinematic Universe."),
        Person("p-mruffalo", null, "Mark Ruffalo", "Actor", "American", "Four-time Oscar nominee portraying Bruce Banner / Hulk."),
        Person("p-jbrolin", null, "Josh Brolin", "Actor", "American", "Acclaimed actor behind Thanos in Avengers and Gurney Halleck in Dune."),
        Person("p-ppascal", null, "Pedro Pascal", "Actor", "Chilean-American", "Star of The Last of Us and Reed Richards in the MCU."),
        Person("f-pugh", null, "Florence Pugh", "Actor", "British", "Oscar-nominated British actress known for Dune: Part Two, Oppenheimer, and Yelena Belova."),
        Person("p-ranbir", null, "Ranbir Kapoor", "Actor", "Indian", "Leading Hindi film star portraying Rama in Nitesh Tiwari's Ramayana."),
        Person("p-saipallavi", null, "Sai Pallavi", "Actor", "Indian", "Beloved South Indian actress starring as Sita in Ramayana."),
        Person("p-mdamon", null, "Matt Damon", "Actor", "American", "Oscar-winning writer-actor starring as Odysseus in The Odyssey."),
        Person("p-tholland", null, "Tom Holland", "Actor", "British", "British star of Spider-Man: Brand New Day and The Odyssey."),
        Person("p-ahathaway", null, "Anne Hathaway", "Actor", "American", "Oscar-winning actress starring in Interstellar and The Odyssey."),
        Person("zendaya", null, "Zendaya", "Actor", "American", "Two-time Emmy winner starring in Dune and Spider-Man: Brand New Day."),
        Person("p-ssink", null, "Sadie Sink", "Actor", "American", "Breakout star of Stranger Things and Spider-Man: Brand New Day."),
        Person("p-ranveer", null, "Ranveer Singh", "Actor", "Indian", "Dynamic Bollywood star leading the Dhurandhar action franchise."),
        Person("p-arjunrampal", null, "Arjun Rampal", "Actor", "Indian", "National Award-winning Hindi film actor."),
        Person("p-rajini", null, "Rajinikanth", "Actor", "Indian", "Cultural icon and Superstar of Tamil and Indian cinema."),
        Person("p-sjsuryah", null, "S. J. Suryah", "Actor", "Indian", "Tamil actor-director celebrated for electric antagonist roles."),
        Person("p-ramyakrishnan", null, "Ramya Krishnan", "Actor", "Indian", "Veteran South Indian actress iconic for Baahubali and Jailer."),
        Person("p-janhvi", null, "Janhvi Kapoor", "Actor", "Indian", "Hindi and Telugu actress starring in Devara and Peddi."),
        Person("p-shivarajkumar", null, "Shiva Rajkumar", "Actor", "Indian", "Kannada cinema legend appearing in Jailer and Peddi."),
        Person("t-chalamet", null, "Timothée Chalamet", "Actor", "American-French", "Oscar-nominated lead of the Dune trilogy, Wonka, and A Complete Unknown."),
        Person("p-rpattinson", null, "Robert Pattinson", "Actor", "British", "Star of The Batman, Dune: Part Three, and The Odyssey."),
        Person("p-maheshbabu", null, "Mahesh Babu", "Actor", "Indian", "Telugu superstar headlining S. S. Rajamouli's Varanasi."),
        Person("p-priyanka", null, "Priyanka Chopra", "Actor", "Indian", "Global Indian actress starring in Varanasi."),
        Person("p-prithviraj", null, "Prithviraj Sukumaran", "Actor", "Indian", "Malayalam actor-director starring in Salaar and Varanasi."),
        Person("p-cfarrell", null, "Colin Farrell", "Actor", "Irish", "Acclaimed Irish actor portraying Oz Cobb / The Penguin."),
        Person("p-sstan", null, "Sebastian Stan", "Actor", "Romanian-American", "MCU veteran joining The Batman: Part II as Harvey Dent."),
        Person("p-songkangho", null, "Song Kang-ho", "Actor", "South Korean", "Legendary South Korean actor and Cannes Best Actor winner."),
        Person("p-choiwooshik", null, "Choi Woo-shik", "Actor", "South Korean", "Korean star of Parasite and Train to Busan."),
        Person("p-parksodam", null, "Park So-dam", "Actor", "South Korean", "South Korean actress known internationally for Parasite."),
        Person("p-rhiiragi", null, "Rumi Hiiragi", "Actor", "Japanese", "Japanese actress who voiced Chihiro in Spirited Away."),
        Person("p-mirino", null, "Miyu Irino", "Actor", "Japanese", "Japanese voice actor known for Haku in Spirited Away."),
        Person("p-mnatsuki", null, "Mari Natsuki", "Actor", "Japanese", "Veteran Japanese actress and singer who voiced Yubaba."),
        Person("p-mbrando", null, "Marlon Brando", "Actor", "American", "Two-time Oscar winner who revolutionized screen acting in The Godfather."),
        Person("p-apacino", null, "Al Pacino", "Actor", "American", "Screen legend famed for Michael Corleone in The Godfather."),
        Person("p-jcaan", null, "James Caan", "Actor", "American", "Acclaimed American actor unforgettable as Sonny Corleone."),
        Person("p-mmcconaughey", null, "Matthew McConaughey", "Actor", "American", "Academy Award-winning lead of Interstellar."),
        Person("p-jchastain", null, "Jessica Chastain", "Actor", "American", "Oscar-winning actress celebrated for Interstellar and Zero Dark Thirty."),
        Person("p-atautou", null, "Audrey Tautou", "Actor", "French", "French star who captured hearts worldwide in Amélie."),
        Person("p-mkassovitz", null, "Mathieu Kassovitz", "Actor", "French", "French actor and acclaimed filmmaker of La Haine."),
        Person("p-rufus", null, "Rufus", "Actor", "French", "Veteran French character actor known for his collaborations with Jeunet."),
        Person("p-pnoiret", null, "Philippe Noiret", "Actor", "French", "Beloved French actor immortalized as Alfredo in Cinema Paradiso."),
        Person("p-scascio", null, "Salvatore Cascio", "Actor", "Italian", "BAFTA-winning child star of Cinema Paradiso."),
        Person("p-jperrin", null, "Jacques Perrin", "Actor", "French", "French actor and documentarian who played adult Salvatore.")
    )

    private val personMap: Map<String, Person> = castDirectory.associateBy { it.id }

    private fun credit(personId: String, character: String): CastCredit {
        val p = personMap[personId]
        return CastCredit(personId = personId, character = character, name = p?.name ?: personId)
    }

    private fun directorNameOf(directorId: String): String = personMap[directorId]?.name ?: ""

    val curatedMovies: List<Movie> = listOf(
        // ================= INDIAN MOVIES =================
        Movie(
            id = "m-rrr",
            title = "RRR",
            tagline = "Rise. Roar. Revolt.",
            year = 2022,
            releaseDate = "2022-03-25",
            runtime = "3h 07m",
            runtimeMinutes = 187,
            language = "Telugu",
            genres = listOf("Action", "Drama", "Historical"),
            directorId = "d-rajamouli",
            directorName = directorNameOf("d-rajamouli"),
            producers = listOf(credit("pr-danayya", "Producer")),
            featured = true,
            budget = 72_000_000L,
            revenue = 166_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("DVV Entertainment", "IN")),
            productionCountries = listOf("India"),
            synopsis = "A fearless revolutionary and an officer in the British force, who once shared a deep bond, decide to join forces and chart out an inspirational path of freedom against despotic rulers in 1920s India.",
            cast = listOf(
                credit("p-ntr", "Komaram Bheem"),
                credit("p-ramcharan", "Alluri Sitarama Raju"),
                credit("p-aliabhatt", "Sita")
            ),
            posterTheme = PosterTheme(0xFFFEE2E2, 0xFFFECACA, 0xFFB91C1C, 0xFF7F1D1D, "fire"),
            trailers = listOf(VideoTrailer("tr-rrr", "RRR Official Trailer", "YouTube", "f_vbAtFSEc0", "Trailer")),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(8, "Netflix", "", "Stream"), WatchProvider(232, "ZEE5", "", "Stream"))),
            baseRating = 9.5,
            reviews = listOf(
                ReviewItem("r-rrr1", "m-rrr", "RRR", "Aarav Reddy", 10, "Pure maximalist cinema at its finest", "S. S. Rajamouli blends mythic brotherhood, jaw-dropping practical stunts, and electrifying music into a three-hour adrenaline rush.", "2022-03-27", 64)
            )
        ),
        Movie(
            id = "m-baahubali2",
            title = "Baahubali 2: The Conclusion",
            tagline = "Why did Kattappa kill Baahubali?",
            year = 2017,
            releaseDate = "2017-04-28",
            runtime = "2h 47m",
            runtimeMinutes = 167,
            language = "Telugu",
            genres = listOf("Action", "Drama", "Fantasy"),
            directorId = "d-rajamouli",
            directorName = directorNameOf("d-rajamouli"),
            budget = 37_000_000L,
            revenue = 278_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Arka Media Works", "IN")),
            productionCountries = listOf("India"),
            synopsis = "When Shiva learns about his heritage as the son of the legendary warrior Amarendra Baahubali, he seeks answers and confronts the tyrannical ruler Bhallaladeva to reclaim the throne of Mahishmati.",
            cast = listOf(
                credit("p-prabhas", "Amarendra / Mahendra Baahubali"),
                credit("p-rana", "Bhallaladeva"),
                credit("p-anushka", "Devasena")
            ),
            posterTheme = PosterTheme(0xFFFEF3C7, 0xFFFDE68A, 0xFFD97706, 0xFF78350F, "crown"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(8, "Netflix", "", "Stream"), WatchProvider(122, "Disney+ Hotstar", "", "Stream"))),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-bb1", "m-baahubali2", "Baahubali 2: The Conclusion", "Kavya Nair", 9, "A landmark Indian epic", "Grand palace sets, unforgettable character arcs, and a royal soundtrack that redefined pan-Indian blockbusters.", "2017-05-02", 51)
            )
        ),
        Movie(
            id = "m-kalki",
            title = "Kalki 2898 AD",
            tagline = "Everything is about to change.",
            year = 2024,
            releaseDate = "2024-06-27",
            runtime = "3h 01m",
            runtimeMinutes = 181,
            language = "Telugu",
            genres = listOf("Sci-Fi", "Action", "Fantasy"),
            directorId = "d-nagashwin",
            directorName = directorNameOf("d-nagashwin"),
            producers = listOf(credit("pr-aswini", "Producer")),
            budget = 75_000_000L,
            revenue = 138_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Vyjayanthi Movies", "IN")),
            productionCountries = listOf("India"),
            synopsis = "In the dystopian city of Kashi in 2898 AD, a bounty hunter, an immortal warrior from ancient mythology, and a mysterious pregnant fugitive collide in a battle for the future of humanity.",
            cast = listOf(
                credit("p-prabhas", "Bhairava"),
                credit("p-amitabh", "Ashwatthama"),
                credit("p-deepika", "SUM-80 / Sumathi")
            ),
            posterTheme = PosterTheme(0xFFFFEDD5, 0xFFFED7AA, 0xFFC2410C, 0xFF7C2D12, "desert"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(119, "Prime Video", "", "Stream"), WatchProvider(8, "Netflix", "", "Stream"))),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-k1", "m-kalki", "Kalki 2898 AD", "Rohan Varma", 9, "Mythology meets cyberpunk spectacle", "Amitabh Bachchan steals every frame as Ashwatthama, and the climax sets up an exhilarating cinematic universe.", "2024-06-29", 38)
            )
        ),
        Movie(
            id = "m-3idiots",
            title = "3 Idiots",
            tagline = "All is well.",
            year = 2009,
            releaseDate = "2009-12-25",
            runtime = "2h 50m",
            runtimeMinutes = 170,
            language = "Hindi",
            genres = listOf("Comedy", "Drama"),
            directorId = "d-hirani",
            directorName = directorNameOf("d-hirani"),
            budget = 11_000_000L,
            revenue = 90_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Vinod Chopra Films", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Two friends embark on a road trip to find their long-lost college companion who inspired them to think differently, even as the rest of the world called them idiots.",
            cast = listOf(
                credit("p-aamir", "Rancho"),
                credit("p-madhavan", "Farhan Qureshi"),
                credit("p-sharman", "Raju Rastogi")
            ),
            posterTheme = PosterTheme(0xFFFEF9C3, 0xFFFEF08A, 0xFFCA8A04, 0xFF713F12, "campus"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(119, "Prime Video", "", "Stream"))),
            baseRating = 9.6,
            reviews = listOf(
                ReviewItem("r-3i1", "m-3idiots", "3 Idiots", "Meera Iyer", 10, "Timeless warmth and sharp satire", "Balances laugh-out-loud humor with a heartfelt critique of academic pressure that still resonates across generations.", "2010-01-12", 77)
            )
        ),
        Movie(
            id = "m-dangal",
            title = "Dangal",
            tagline = "Mhari chhoriyan chhoron se kam hain ke?",
            year = 2016,
            releaseDate = "2016-12-23",
            runtime = "2h 41m",
            runtimeMinutes = 161,
            language = "Hindi",
            genres = listOf("Drama", "Sports", "Biography"),
            directorId = "d-ntiwari",
            directorName = directorNameOf("d-ntiwari"),
            budget = 10_400_000L,
            revenue = 305_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Aamir Khan Productions", "IN"), StudioInfo("UTV Motion Pictures", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Former wrestler Mahavir Singh Phogat trains his daughters Geeta and Babita to become India's first world-class female wrestlers, defying deep-rooted societal expectations.",
            cast = listOf(
                credit("p-aamir", "Mahavir Singh Phogat"),
                credit("p-fatima", "Geeta Phogat"),
                credit("p-sanya", "Babita Kumari")
            ),
            posterTheme = PosterTheme(0xFFFFEDD5, 0xFFFDBA74, 0xFFEA580C, 0xFF7C2D12, "arena"),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-dg1", "m-dangal", "Dangal", "Siddharth Rao", 9, "Gripping sports drama with real grit", "Every wrestling bout feels authentic and emotionally earned, anchored by committed performances from the entire cast.", "2016-12-26", 44)
            )
        ),
        Movie(
            id = "m-vikram",
            title = "Vikram",
            tagline = "Once upon a time there lived a ghost.",
            year = 2022,
            releaseDate = "2022-06-03",
            runtime = "2h 55m",
            runtimeMinutes = 175,
            language = "Tamil",
            genres = listOf("Action", "Thriller", "Crime"),
            directorId = "d-lokesh",
            directorName = directorNameOf("d-lokesh"),
            budget = 18_000_000L,
            revenue = 56_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Raaj Kamal Films International", "IN")),
            productionCountries = listOf("India"),
            synopsis = "A special investigator uncovers a massive drug syndicate while probing a string of masked vigilante killings, leading straight to a legendary retired black-ops commander.",
            cast = listOf(
                credit("p-kamal", "Vikram"),
                credit("p-vsethupathi", "Sandhanam"),
                credit("p-fahadh", "Amar")
            ),
            posterTheme = PosterTheme(0xFFF1F5F9, 0xFFE2E8F0, 0xFF334155, 0xFF0F172A, "noir"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(122, "Disney+ Hotstar", "", "Stream"))),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-vk1", "m-vikram", "Vikram", "Pranav Subramanian", 9, "High-octane thriller with an iconic score", "Lokesh Kanagaraj orchestrates a razor-sharp cat-and-mouse action spectacle powered by three powerhouse actors.", "2022-06-06", 49)
            )
        ),
        Movie(
            id = "m-kgf2",
            title = "K.G.F: Chapter 2",
            tagline = "The world is my territory.",
            year = 2022,
            releaseDate = "2022-04-14",
            runtime = "2h 48m",
            runtimeMinutes = 168,
            language = "Kannada",
            genres = listOf("Action", "Crime", "Drama"),
            directorId = "d-pneel",
            directorName = directorNameOf("d-pneel"),
            budget = 14_000_000L,
            revenue = 162_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Hombale Films", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Now the feared ruler of the Kolar Gold Fields, Rocky must defend his empire from ruthless rivals, vengeful heirs, and the Indian Prime Minister herself.",
            cast = listOf(
                credit("p-yash", "Rocky"),
                credit("p-sanjaydutt", "Adheera"),
                credit("p-srinidhi", "Reena Desai")
            ),
            posterTheme = PosterTheme(0xFFFEF3C7, 0xFFFCD34D, 0xFFA16207, 0xFF422006, "gold"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(119, "Prime Video", "", "Stream"))),
            baseRating = 8.9,
            reviews = listOf(
                ReviewItem("r-kgf1", "m-kgf2", "K.G.F: Chapter 2", "Nikhil Gowda", 9, "Relentless mass elevation and style", "Yash commands the screen with larger-than-life swagger, backed by thunderous editing and production design.", "2022-04-16", 41)
            )
        ),
        Movie(
            id = "m-manjummel",
            title = "Manjummel Boys",
            tagline = "Friendship tested in the darkest depths.",
            year = 2024,
            releaseDate = "2024-02-22",
            runtime = "2h 15m",
            runtimeMinutes = 135,
            language = "Malayalam",
            genres = listOf("Thriller", "Adventure", "Drama"),
            directorId = "d-chidambaram",
            directorName = directorNameOf("d-chidambaram"),
            budget = 2_400_000L,
            revenue = 29_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Parava Films", "IN")),
            productionCountries = listOf("India"),
            synopsis = "A group of friends from Kochi vacationing in Kodaikanal face a harrowing race against time when one of them falls into the treacherous Guna Caves.",
            cast = listOf(
                credit("p-soubin", "Siju David / Kuttan"),
                credit("p-sreenath", "Subhash"),
                credit("p-balu", "Sixen")
            ),
            posterTheme = PosterTheme(0xFFDCFCE7, 0xFFBBF7D0, 0xFF15803D, 0xFF14532D, "forest"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(122, "Disney+ Hotstar", "", "Stream"))),
            baseRating = 9.4,
            reviews = listOf(
                ReviewItem("r-mb1", "m-manjummel", "Manjummel Boys", "Ananya Menon", 10, "Edge-of-your-seat survival drama", "Grounded, claustrophobic, and deeply moving—a triumph of sound design and genuine camaraderie.", "2024-02-26", 39)
            )
        ),

        // ================= AVENGERS SAGA =================
        Movie(
            id = "m-avengers1",
            title = "The Avengers",
            tagline = "Some assembly required.",
            year = 2012,
            releaseDate = "2012-05-04",
            runtime = "2h 23m",
            runtimeMinutes = 143,
            language = "English",
            genres = listOf("Action", "Sci-Fi", "Adventure"),
            directorId = "d-whedon",
            directorName = directorNameOf("d-whedon"),
            producers = listOf(credit("pr-feige", "Producer")),
            budget = 220_000_000L,
            revenue = 1_518_815_515L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Marvel Studios", "US")),
            productionCountries = listOf("United States"),
            synopsis = "Earth's mightiest heroes must learn to fight as a team when Loki and his alien army threaten to enslave humanity using the power of the Tesseract.",
            cast = listOf(
                credit("p-rdj", "Tony Stark / Iron Man"),
                credit("p-cevans", "Steve Rogers / Captain America"),
                credit("p-sjohansson", "Natasha Romanoff / Black Widow")
            ),
            posterTheme = PosterTheme(0xFFDBEAFE, 0xFFBFDBFE, 0xFF1D4ED8, 0xFF1E3A8A, "city"),
            watchProviders = WatchProvidersResult("US", stream = listOf(WatchProvider(337, "Disney+", "", "Stream"))),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-av1", "m-avengers1", "The Avengers", "Lucas Grant", 9, "The crossover event that changed cinema", "Witty banter, iconic team shots, and an unforgettable Battle of New York that still holds up.", "2012-05-06", 55)
            )
        ),
        Movie(
            id = "m-avengers2",
            title = "Avengers: Age of Ultron",
            tagline = "A new age begins.",
            year = 2015,
            releaseDate = "2015-05-01",
            runtime = "2h 21m",
            runtimeMinutes = 141,
            language = "English",
            genres = listOf("Action", "Sci-Fi", "Adventure"),
            directorId = "d-whedon",
            directorName = directorNameOf("d-whedon"),
            producers = listOf(credit("pr-feige", "Producer")),
            budget = 250_000_000L,
            revenue = 1_405_403_694L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Marvel Studios", "US")),
            productionCountries = listOf("United States"),
            synopsis = "When Tony Stark and Bruce Banner attempt to jump-start a peacekeeping AI, they inadvertently create Ultron, a sentient machine bent on human extinction.",
            cast = listOf(
                credit("p-rdj", "Tony Stark / Iron Man"),
                credit("p-chemsworth", "Thor"),
                credit("p-mruffalo", "Bruce Banner / Hulk")
            ),
            posterTheme = PosterTheme(0xFFE2E8F0, 0xFFCBD5E1, 0xFFDC2626, 0xFF1E293B, "steel"),
            watchProviders = WatchProvidersResult("US", stream = listOf(WatchProvider(337, "Disney+", "", "Stream"))),
            baseRating = 8.0,
            reviews = listOf(
                ReviewItem("r-av2", "m-avengers2", "Avengers: Age of Ultron", "Hannah Brooks", 8, "A pivotal chapter for the team", "Introduces Vision and Wanda while planting the emotional fractures that pay off across the rest of the saga.", "2015-05-03", 29)
            )
        ),
        Movie(
            id = "m-avengers3",
            title = "Avengers: Infinity War",
            tagline = "An entire universe. Once and for all.",
            year = 2018,
            releaseDate = "2018-04-27",
            runtime = "2h 29m",
            runtimeMinutes = 149,
            language = "English",
            genres = listOf("Action", "Sci-Fi", "Adventure"),
            directorId = "d-russos",
            directorName = directorNameOf("d-russos"),
            producers = listOf(credit("pr-feige", "Producer")),
            featured = true,
            budget = 316_000_000L,
            revenue = 2_052_415_039L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Marvel Studios", "US")),
            productionCountries = listOf("United States"),
            synopsis = "The Avengers and their cosmic allies must be willing to sacrifice everything to stop the powerful Thanos before his quest for all six Infinity Stones wipes out half of all life.",
            cast = listOf(
                credit("p-rdj", "Tony Stark / Iron Man"),
                credit("p-jbrolin", "Thanos"),
                credit("p-chemsworth", "Thor")
            ),
            posterTheme = PosterTheme(0xFFF3E8FF, 0xFFE9D5FF, 0xFF7E22CE, 0xFF3B0764, "cosmos"),
            watchProviders = WatchProvidersResult("US", stream = listOf(WatchProvider(337, "Disney+", "", "Stream"))),
            baseRating = 9.5,
            reviews = listOf(
                ReviewItem("r-av3", "m-avengers3", "Avengers: Infinity War", "Devon Carter", 10, "Relentless pacing and a jaw-dropping finale", "A staggering juggling act of dozens of heroes that dares to hand the spotlight to its chilling villain.", "2018-04-29", 81)
            )
        ),
        Movie(
            id = "m-avengers4",
            title = "Avengers: Endgame",
            tagline = "Avenge the fallen.",
            year = 2019,
            releaseDate = "2019-04-26",
            runtime = "3h 01m",
            runtimeMinutes = 181,
            language = "English",
            genres = listOf("Action", "Sci-Fi", "Drama"),
            directorId = "d-russos",
            directorName = directorNameOf("d-russos"),
            producers = listOf(credit("pr-feige", "Producer")),
            featured = true,
            budget = 356_000_000L,
            revenue = 2_799_439_100L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Marvel Studios", "US")),
            productionCountries = listOf("United States"),
            synopsis = "Adrift after Thanos's devastating victory, the surviving Avengers assemble one last time to execute a daring time heist and restore order to the universe.",
            cast = listOf(
                credit("p-rdj", "Tony Stark / Iron Man"),
                credit("p-cevans", "Steve Rogers / Captain America"),
                credit("p-sjohansson", "Natasha Romanoff / Black Widow")
            ),
            posterTheme = PosterTheme(0xFFEDE9FE, 0xFFDDD6FE, 0xFF6D28D9, 0xFF2E1065, "eclipse"),
            watchProviders = WatchProvidersResult("US", stream = listOf(WatchProvider(337, "Disney+", "", "Stream"))),
            baseRating = 9.7,
            reviews = listOf(
                ReviewItem("r-av4", "m-avengers4", "Avengers: Endgame", "Clara Bennett", 10, "The ultimate cinematic payoff", "A deeply emotional farewell to a decade of storytelling that culminates in the greatest theater-cheering climax ever filmed.", "2019-04-28", 96)
            )
        ),
        Movie(
            id = "m-avengers5",
            title = "Avengers: Doomsday",
            tagline = "Doom approaches.",
            year = 2026,
            releaseDate = "2026-12-18",
            runtime = "2h 30m",
            runtimeMinutes = 150,
            language = "English",
            genres = listOf("Action", "Sci-Fi", "Upcoming"),
            directorId = "d-russos",
            directorName = directorNameOf("d-russos"),
            producers = listOf(credit("pr-feige", "Producer")),
            featured = true,
            budget = 350_000_000L,
            revenue = 0L,
            releaseStatus = "Upcoming",
            studios = listOf(StudioInfo("Marvel Studios", "US"), StudioInfo("AGBO", "US")),
            productionCountries = listOf("United States"),
            synopsis = "As the multiverse fractures, heroes from across Earth and alternate realities must unite against Victor von Doom—a brilliant ruler mastering both science and sorcery with a vendetta against the cosmos.",
            cast = listOf(
                credit("p-rdj", "Victor von Doom / Doctor Doom"),
                credit("p-cevans", "Steve Rogers"),
                credit("p-chemsworth", "Thor")
            ),
            posterTheme = PosterTheme(0xFFDCFCE7, 0xFFA7F3D0, 0xFF047857, 0xFF064E3B, "eclipse"),
            baseRating = 0.0
        ),
        Movie(
            id = "m-avengers6",
            title = "Avengers: Secret Wars",
            tagline = "Worlds will collide.",
            year = 2027,
            releaseDate = "2027-12-17",
            runtime = "TBA",
            runtimeMinutes = 0,
            language = "English",
            genres = listOf("Action", "Sci-Fi", "Upcoming"),
            directorId = "d-russos",
            directorName = directorNameOf("d-russos"),
            producers = listOf(credit("pr-feige", "Producer")),
            budget = 0L,
            revenue = 0L,
            releaseStatus = "In Production",
            studios = listOf(StudioInfo("Marvel Studios", "US"), StudioInfo("AGBO", "US")),
            productionCountries = listOf("United States"),
            synopsis = "Following the cataclysmic events of Doomsday, surviving heroes from across the multiverse wage a final battle for reality itself in the grand culmination of the Multiverse Saga.",
            cast = listOf(
                credit("p-rdj", "Victor von Doom / Doctor Doom"),
                credit("p-ppascal", "Reed Richards / Mister Fantastic"),
                credit("f-pugh", "Yelena Belova")
            ),
            posterTheme = PosterTheme(0xFFE0E7FF, 0xFFC7D2FE, 0xFF4338CA, 0xFF1E1B4B, "cosmos"),
            baseRating = 0.0
        ),

        // ================= 2026 RELEASES =================
        Movie(
            id = "m-ramayana1",
            title = "Ramayana: Part 1",
            tagline = "An eternal epic reborn.",
            year = 2026,
            releaseDate = "2026-11-06",
            runtime = "3h 15m",
            runtimeMinutes = 195,
            language = "Hindi",
            genres = listOf("Action", "Drama", "Fantasy"),
            directorId = "d-ntiwari",
            directorName = directorNameOf("d-ntiwari"),
            featured = true,
            budget = 100_000_000L,
            revenue = 245_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Prime Focus Studios", "IN"), StudioInfo("Monster Mind Creations", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Nitesh Tiwari brings Valmiki's timeless epic to the screen with grand scale and visual artistry, chronicling Prince Rama's exile, his bond with Sita, and the looming shadow of the formidable King Ravana.",
            cast = listOf(
                credit("p-ranbir", "Rama"),
                credit("p-yash", "Ravana"),
                credit("p-saipallavi", "Sita")
            ),
            posterTheme = PosterTheme(0xFFFEF3C7, 0xFFFDE68A, 0xFFB45309, 0xFF78350F, "crown"),
            baseRating = 9.6,
            reviews = listOf(
                ReviewItem("r-ram1", "m-ramayana1", "Ramayana: Part 1", "Vikramaditya Joshi", 10, "Breathtaking scale and soul", "Hans Zimmer and A. R. Rahman's score elevates every sequence, while Ranbir Kapoor, Sai Pallavi, and Yash deliver monumental performances.", "2026-11-08", 72)
            )
        ),
        Movie(
            id = "m-odyssey",
            title = "The Odyssey",
            tagline = "Defy the gods. Find your way home.",
            year = 2026,
            releaseDate = "2026-07-17",
            runtime = "2h 53m",
            runtimeMinutes = 173,
            language = "English",
            genres = listOf("Adventure", "Fantasy", "Drama"),
            directorId = "d-nolan",
            directorName = directorNameOf("d-nolan"),
            producers = listOf(credit("pr-emma", "Producer")),
            featured = true,
            budget = 250_000_000L,
            revenue = 1_120_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Syncopy", "GB"), StudioInfo("Universal Pictures", "US")),
            productionCountries = listOf("United Kingdom", "United States"),
            synopsis = "Following the fall of Troy, Greek King Odysseus endures a perilous ten-year voyage across mythic seas and monstrous trials to reunite with his wife Penelope and son Telemachus in Ithaca.",
            cast = listOf(
                credit("p-mdamon", "Odysseus"),
                credit("p-tholland", "Telemachus"),
                credit("p-ahathaway", "Penelope")
            ),
            posterTheme = PosterTheme(0xFFE0F2FE, 0xFFBAE6FD, 0xFF0369A1, 0xFF0C4A6E, "ocean"),
            baseRating = 9.5,
            reviews = listOf(
                ReviewItem("r-od1", "m-odyssey", "The Odyssey", "Sophia Laurent", 10, "Nolan turns Homer into haunting IMAX thunder", "Tactile practical storms, a grizzled career-best turn from Matt Damon, and Ludwig Göransson's hypnotic score make this unforgettable.", "2026-07-19", 68)
            )
        ),
        Movie(
            id = "m-spiderman-bnd",
            title = "Spider-Man: Brand New Day",
            tagline = "The world forgot Peter Parker. It never forgot Spider-Man.",
            year = 2026,
            releaseDate = "2026-07-31",
            runtime = "2h 25m",
            runtimeMinutes = 145,
            language = "English",
            genres = listOf("Action", "Adventure", "Sci-Fi"),
            directorId = "d-cretton",
            directorName = directorNameOf("d-cretton"),
            producers = listOf(credit("pr-feige", "Producer")),
            featured = true,
            budget = 200_000_000L,
            revenue = 1_185_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Columbia Pictures", "US"), StudioInfo("Marvel Studios", "US")),
            productionCountries = listOf("United States"),
            synopsis = "Living anonymously after the world erased his identity, Peter Parker dedicates himself full-time to protecting New York City until evolving abilities and a powerful new psychic threat upend his solitary life.",
            cast = listOf(
                credit("p-tholland", "Peter Parker / Spider-Man"),
                credit("zendaya", "MJ"),
                credit("p-ssink", "Jean Grey")
            ),
            posterTheme = PosterTheme(0xFFFFE4E6, 0xFFFECDD3, 0xFFBE123C, 0xFF881337, "city"),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-sp1", "m-spiderman-bnd", "Spider-Man: Brand New Day", "Ethan Park", 9, "A soulful, high-flying fresh start", "Destin Daniel Cretton brings kinetic street-level action and real emotional stakes to Peter Parker's toughest chapter yet.", "2026-08-02", 59)
            )
        ),
        Movie(
            id = "m-dhurandhar2",
            title = "Dhurandhar: The Revenge",
            tagline = "No mercy. No retreat.",
            year = 2026,
            releaseDate = "2026-03-19",
            runtime = "2h 44m",
            runtimeMinutes = 164,
            language = "Hindi",
            genres = listOf("Action", "Thriller"),
            directorId = "d-adhar",
            directorName = directorNameOf("d-adhar"),
            budget = 32_000_000L,
            revenue = 112_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("B62 Studios", "IN"), StudioInfo("Jio Studios", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Returning to the shadowy world of covert operations, a relentless operative launches a high-stakes mission of retribution against an international terror network.",
            cast = listOf(
                credit("p-ranveer", "Lead Operative"),
                credit("p-sanjaydutt", "Antagonist"),
                credit("p-arjunrampal", "Intelligence Handler")
            ),
            posterTheme = PosterTheme(0xFFFEE2E2, 0xFFFCA5A5, 0xFF991B1B, 0xFF450A0A, "noir"),
            baseRating = 8.9,
            reviews = listOf(
                ReviewItem("r-dh1", "m-dhurandhar2", "Dhurandhar: The Revenge", "Kabir Malhotra", 9, "Taut, gritty, and explosive", "Aditya Dhar delivers a bruising espionage sequel that dominated the 2026 box office with nonstop tension.", "2026-03-23", 47)
            )
        ),
        Movie(
            id = "m-jailer2",
            title = "Jailer 2",
            tagline = "Tiger is back on the prowl.",
            year = 2026,
            releaseDate = "2026-06-12",
            runtime = "2h 40m",
            runtimeMinutes = 160,
            language = "Tamil",
            genres = listOf("Action", "Comedy", "Thriller"),
            directorId = "d-nelson",
            directorName = directorNameOf("d-nelson"),
            budget = 36_000_000L,
            revenue = 94_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Sun Pictures", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Retired jailer \"Tiger\" Muthuvel Pandian is pulled out of quiet family life once more when a ruthless criminal empire targets those closest to him.",
            cast = listOf(
                credit("p-rajini", "Muthuvel Pandian"),
                credit("p-sjsuryah", "Rival Crime Boss"),
                credit("p-ramyakrishnan", "Vijaya Pandian")
            ),
            posterTheme = PosterTheme(0xFFFEF9C3, 0xFFFDE047, 0xFFA16207, 0xFF422006, "fire"),
            baseRating = 8.8,
            reviews = listOf(
                ReviewItem("r-jl1", "m-jailer2", "Jailer 2", "Karthik Sundar", 9, "Swagger, dark humor, and pure theater euphoria", "Rajinikanth and S. J. Suryah play off each other brilliantly in Nelson's slick, crowd-pleasing sequel.", "2026-06-15", 43)
            )
        ),
        Movie(
            id = "m-peddi",
            title = "Peddi",
            tagline = "Born from the soil, built for glory.",
            year = 2026,
            releaseDate = "2026-03-27",
            runtime = "2h 38m",
            runtimeMinutes = 158,
            language = "Telugu",
            genres = listOf("Action", "Drama", "Sports"),
            directorId = "d-buchibabu",
            directorName = directorNameOf("d-buchibabu"),
            budget = 35_000_000L,
            revenue = 86_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Vriddhi Cinemas", "IN"), StudioInfo("Mythri Movie Makers", "IN")),
            productionCountries = listOf("India"),
            synopsis = "Set in rugged rural Andhra, a fierce underdog rises through grit and raw passion to unite his village and challenge entrenched local power.",
            cast = listOf(
                credit("p-ramcharan", "Peddi"),
                credit("p-janhvi", "Female Lead"),
                credit("p-shivarajkumar", "Mentor")
            ),
            posterTheme = PosterTheme(0xFFFFEDD5, 0xFFFED7AA, 0xFFC2410C, 0xFF7C2D12, "arena"),
            baseRating = 8.9,
            reviews = listOf(
                ReviewItem("r-pd1", "m-peddi", "Peddi", "Sai Kiran", 9, "Raw emotion and powerhouse star presence", "Ram Charan transforms completely for Buchi Babu Sana's earthy, crowd-rousing rural drama.", "2026-03-30", 35)
            )
        ),

        // ================= UPCOMING MOVIES (LATE 2026 - 2028) =================
        Movie(
            id = "m-dune3",
            title = "Dune: Part Three",
            tagline = "Every empire has its reckoning.",
            year = 2026,
            releaseDate = "2026-12-18",
            runtime = "2h 30m",
            runtimeMinutes = 150,
            language = "English",
            genres = listOf("Sci-Fi", "Drama", "Upcoming"),
            directorId = "d-villeneuve",
            directorName = directorNameOf("d-villeneuve"),
            featured = true,
            budget = 200_000_000L,
            revenue = 0L,
            releaseStatus = "Upcoming",
            studios = listOf(StudioInfo("Legendary Pictures", "US"), StudioInfo("Warner Bros. Pictures", "US")),
            productionCountries = listOf("United States"),
            synopsis = "Worshipped by the Fremen and feared across the galaxy, Emperor Paul Atreides confronts the devastating cost of his holy war as conspiracies close in from every side.",
            cast = listOf(
                credit("t-chalamet", "Paul Atreides"),
                credit("zendaya", "Chani"),
                credit("p-rpattinson", "Scytale")
            ),
            posterTheme = PosterTheme(0xFFFEF3C7, 0xFFFCD34D, 0xFF92400E, 0xFF451A03, "desert"),
            baseRating = 0.0
        ),
        Movie(
            id = "m-varanasi",
            title = "Varanasi",
            tagline = "An adventure across ancient worlds.",
            year = 2027,
            releaseDate = "2027-04-07",
            runtime = "TBA",
            runtimeMinutes = 0,
            language = "Telugu",
            genres = listOf("Action", "Adventure", "Upcoming"),
            directorId = "d-rajamouli",
            directorName = directorNameOf("d-rajamouli"),
            featured = true,
            budget = 120_000_000L,
            revenue = 0L,
            releaseStatus = "In Production",
            studios = listOf(StudioInfo("Sri Durga Arts", "IN")),
            productionCountries = listOf("India"),
            synopsis = "S. S. Rajamouli's globe-trotting IMAX action-adventure spans from the sacred ghats of Varanasi to Africa, Antarctica, and Ancient Rome in a mythic quest starring Mahesh Babu.",
            cast = listOf(
                credit("p-maheshbabu", "Lead Explorer"),
                credit("p-priyanka", "Co-Lead"),
                credit("p-prithviraj", "Antagonist")
            ),
            posterTheme = PosterTheme(0xFFFFEDD5, 0xFFFDBA74, 0xFF9A3412, 0xFF431407, "fire"),
            baseRating = 0.0
        ),
        Movie(
            id = "m-ramayana2",
            title = "Ramayana: Part 2",
            tagline = "The war for dharma begins.",
            year = 2027,
            releaseDate = "2027-10-29",
            runtime = "TBA",
            runtimeMinutes = 0,
            language = "Hindi",
            genres = listOf("Action", "Fantasy", "Upcoming"),
            directorId = "d-ntiwari",
            directorName = directorNameOf("d-ntiwari"),
            budget = 100_000_000L,
            revenue = 0L,
            releaseStatus = "Post Production",
            studios = listOf(StudioInfo("Prime Focus Studios", "IN"), StudioInfo("Monster Mind Creations", "IN")),
            productionCountries = listOf("India"),
            synopsis = "The sweeping conclusion of the epic follows the search for Sita in Lanka, the building of the Rama Setu, and the climactic battle between Rama's army and Ravana's forces.",
            cast = listOf(
                credit("p-ranbir", "Rama"),
                credit("p-yash", "Ravana"),
                credit("p-saipallavi", "Sita")
            ),
            posterTheme = PosterTheme(0xFFFEE2E2, 0xFFFECACA, 0xFF991B1B, 0xFF450A0A, "crown"),
            baseRating = 0.0
        ),
        Movie(
            id = "m-batman2",
            title = "The Batman: Part II",
            tagline = "Winter comes to Gotham.",
            year = 2028,
            releaseDate = "2027-10-01",
            runtime = "TBA",
            runtimeMinutes = 0,
            language = "English",
            genres = listOf("Crime", "Thriller", "Upcoming"),
            directorId = "d-mreeves",
            directorName = directorNameOf("d-mreeves"),
            budget = 200_000_000L,
            revenue = 0L,
            releaseStatus = "In Production",
            studios = listOf(StudioInfo("DC Studios", "US"), StudioInfo("6th & Idaho", "US")),
            productionCountries = listOf("United States"),
            synopsis = "In the frozen aftermath of Gotham City's catastrophic flood, Bruce Wayne investigates a deeper web of municipal corruption as new power brokers rise from the shadows.",
            cast = listOf(
                credit("p-rpattinson", "Bruce Wayne / Batman"),
                credit("p-cfarrell", "Oz Cobb / The Penguin"),
                credit("p-sstan", "Harvey Dent")
            ),
            posterTheme = PosterTheme(0xFFE2E8F0, 0xFFCBD5E1, 0xFF475569, 0xFF0F172A, "noir"),
            baseRating = 0.0
        ),

        // ================= WORLD CINEMA =================
        Movie(
            id = "m-parasite",
            title = "Parasite",
            tagline = "Act like you own the place.",
            year = 2019,
            releaseDate = "2019-05-30",
            runtime = "2h 12m",
            runtimeMinutes = 132,
            language = "Korean",
            genres = listOf("Thriller", "Drama", "Comedy"),
            directorId = "d-bong",
            directorName = directorNameOf("d-bong"),
            featured = true,
            budget = 11_400_000L,
            revenue = 263_136_741L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Barunson E&A", "KR"), StudioInfo("CJ Entertainment", "KR")),
            productionCountries = listOf("South Korea"),
            synopsis = "Greed and class discrimination threaten the newly formed symbiotic relationship between the wealthy Park family and the destitute Kim clan.",
            cast = listOf(
                credit("p-songkangho", "Kim Ki-taek"),
                credit("p-choiwooshik", "Kim Ki-woo"),
                credit("p-parksodam", "Kim Ki-jung")
            ),
            posterTheme = PosterTheme(0xFFECFCCB, 0xFFD9F99D, 0xFF4D7C0F, 0xFF1A2E05, "city"),
            watchProviders = WatchProvidersResult("US", stream = listOf(WatchProvider(15, "Hulu", "", "Stream"), WatchProvider(1899, "Max", "", "Stream"))),
            baseRating = 9.7,
            reviews = listOf(
                ReviewItem("r-pr1", "m-parasite", "Parasite", "Min-ji Seo", 10, "Razor-sharp genre alchemy", "Bong Joon-ho shifts effortlessly from dark comedy to white-knuckle thriller without wasting a single frame.", "2019-11-10", 89)
            )
        ),
        Movie(
            id = "m-spirited",
            title = "Spirited Away",
            tagline = "The tunnel led Chihiro to a mysterious town.",
            year = 2001,
            releaseDate = "2001-07-20",
            runtime = "2h 05m",
            runtimeMinutes = 125,
            language = "Japanese",
            genres = listOf("Animation", "Fantasy", "Adventure"),
            directorId = "d-miyazaki",
            directorName = directorNameOf("d-miyazaki"),
            budget = 19_000_000L,
            revenue = 395_580_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Studio Ghibli", "JP")),
            productionCountries = listOf("Japan"),
            synopsis = "During her family's move to the suburbs, a sullen 10-year-old girl wanders into a world ruled by gods, witches, and spirits, where humans are changed into beasts.",
            cast = listOf(
                credit("p-rhiiragi", "Chihiro Ogino (Voice)"),
                credit("p-mirino", "Haku (Voice)"),
                credit("p-mnatsuki", "Yubaba (Voice)")
            ),
            posterTheme = PosterTheme(0xFFFCE7F3, 0xFFFBCFE8, 0xFFBE185D, 0xFF500724, "floral"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(8, "Netflix", "", "Stream"))),
            baseRating = 9.6,
            reviews = listOf(
                ReviewItem("r-spw1", "m-spirited", "Spirited Away", "Kenji Takahashi", 10, "Pure hand-drawn wonder", "Every frame overflows with imagination, gentle melancholy, and Joe Hisaishi's luminous piano melodies.", "2003-04-14", 74)
            )
        ),
        Movie(
            id = "m-godfather",
            title = "The Godfather",
            tagline = "An offer you can't refuse.",
            year = 1972,
            releaseDate = "1972-03-24",
            runtime = "2h 55m",
            runtimeMinutes = 175,
            language = "English",
            genres = listOf("Crime", "Drama"),
            directorId = "d-coppola",
            directorName = directorNameOf("d-coppola"),
            budget = 6_000_000L,
            revenue = 250_341_816L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Paramount Pictures", "US"), StudioInfo("Alfran Productions", "US")),
            productionCountries = listOf("United States"),
            synopsis = "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant youngest son, Michael Corleone.",
            cast = listOf(
                credit("p-mbrando", "Vito Corleone"),
                credit("p-apacino", "Michael Corleone"),
                credit("p-jcaan", "Sonny Corleone")
            ),
            posterTheme = PosterTheme(0xFFF5F5F4, 0xFFE7E5E4, 0xFF78716C, 0xFF1C1917, "noir"),
            watchProviders = WatchProvidersResult("US", stream = listOf(WatchProvider(531, "Paramount+", "", "Stream"))),
            baseRating = 9.8,
            reviews = listOf(
                ReviewItem("r-gf1", "m-godfather", "The Godfather", "Arthur Pendelton", 10, "The gold standard of American cinema", "Operatic tragedy disguised as a gangster film—impeccably acted, lit, and scored from start to finish.", "2022-03-15", 92)
            )
        ),
        Movie(
            id = "m-interstellar",
            title = "Interstellar",
            tagline = "Mankind was born on Earth. It was never meant to die here.",
            year = 2014,
            releaseDate = "2014-11-07",
            runtime = "2h 49m",
            runtimeMinutes = 169,
            language = "English",
            genres = listOf("Sci-Fi", "Drama", "Adventure"),
            directorId = "d-nolan",
            directorName = directorNameOf("d-nolan"),
            producers = listOf(credit("pr-emma", "Producer")),
            budget = 165_000_000L,
            revenue = 731_000_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Legendary Pictures", "US"), StudioInfo("Syncopy", "GB")),
            productionCountries = listOf("United States", "United Kingdom"),
            synopsis = "When Earth becomes uninhabitable in the future, a former NASA pilot is tasked to pilot a spacecraft along with a team of researchers to find a new planet for humans.",
            cast = listOf(
                credit("p-mmcconaughey", "Joseph Cooper"),
                credit("p-ahathaway", "Dr. Amelia Brand"),
                credit("p-jchastain", "Murphy Cooper")
            ),
            posterTheme = PosterTheme(0xFFE0E7FF, 0xFFC7D2FE, 0xFF3730A3, 0xFF1E1B4B, "cosmos"),
            watchProviders = WatchProvidersResult("IN", stream = listOf(WatchProvider(119, "Prime Video", "", "Stream"), WatchProvider(8, "Netflix", "", "Stream"))),
            baseRating = 9.6,
            reviews = listOf(
                ReviewItem("r-int1", "m-interstellar", "Interstellar", "Nadia Alvarez", 10, "Cosmic awe anchored by a father's love", "Hans Zimmer's pipe organ score and the docking sequence remain unmatched in modern science fiction.", "2014-11-11", 84)
            )
        ),
        Movie(
            id = "m-amelie",
            title = "Amélie",
            tagline = "She'll change your life.",
            year = 2001,
            releaseDate = "2001-04-25",
            runtime = "2h 02m",
            runtimeMinutes = 122,
            language = "French",
            genres = listOf("Comedy", "Romance"),
            directorId = "d-jeunet",
            directorName = directorNameOf("d-jeunet"),
            budget = 10_000_000L,
            revenue = 174_200_000L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Claudie Ossard Productions", "FR"), StudioInfo("UGC", "FR")),
            productionCountries = listOf("France"),
            synopsis = "Despite being caught in her imaginative world, young waitress Amélie decides to help people find happiness around her in Montmartre while discovering love herself.",
            cast = listOf(
                credit("p-atautou", "Amélie Poulain"),
                credit("p-mkassovitz", "Nino Quincampoix"),
                credit("p-rufus", "Raphaël Poulain")
            ),
            posterTheme = PosterTheme(0xFFFEE2E2, 0xFFFECACA, 0xFFDC2626, 0xFF7F1D1D, "floral"),
            baseRating = 9.0,
            reviews = listOf(
                ReviewItem("r-am1", "m-amelie", "Amélie", "Camille Moreau", 9, "Whimsical, radiant, and utterly charming", "A joyous love letter to Paris's smallest pleasures, brimming with visual invention and heart.", "2021-04-25", 36)
            )
        ),
        Movie(
            id = "m-cinema-paradiso",
            title = "Cinema Paradiso",
            tagline = "A celebration of youth, friendship, and the everlasting magic of the movies.",
            year = 1988,
            releaseDate = "1988-11-17",
            runtime = "2h 04m",
            runtimeMinutes = 124,
            language = "Italian",
            genres = listOf("Drama", "Romance"),
            directorId = "d-tornatore",
            directorName = directorNameOf("d-tornatore"),
            budget = 5_000_000L,
            revenue = 13_019_063L,
            releaseStatus = "Released",
            studios = listOf(StudioInfo("Cristaldifilm", "IT"), StudioInfo("Les Films Ariane", "FR")),
            productionCountries = listOf("Italy", "France"),
            synopsis = "A famous film director recalls his childhood in a small Sicilian village, where he fell in love with cinema under the guidance of the local theater's kindly projectionist.",
            cast = listOf(
                credit("p-pnoiret", "Alfredo"),
                credit("p-scascio", "Young Salvatore"),
                credit("p-jperrin", "Adult Salvatore")
            ),
            posterTheme = PosterTheme(0xFFFEF3C7, 0xFFFDE68A, 0xFFB45309, 0xFF78350F, "cinema"),
            baseRating = 9.5,
            reviews = listOf(
                ReviewItem("r-cp1", "m-cinema-paradiso", "Cinema Paradiso", "Marco Bellini", 10, "The purest love letter to film ever made", "Ennio Morricone's score and the final montage will leave anyone who loves movies in tears.", "2020-08-19", 53)
            )
        )
    )

    val allGenres: List<String> = listOf("All") + curatedMovies
        .flatMap { it.genres }
        .distinct()
        .sorted()

    val allLanguages: List<String> = listOf("All") + curatedMovies
        .map { it.language }
        .distinct()
        .sorted()

    fun getPersonById(id: String): Person? = personMap[id]

    fun getMovieById(id: String): Movie? = curatedMovies.find { it.id == id }
}
