package com.lokerid.app.data.api

import com.lokerid.app.data.model.Job

/**
 * Mock data source for demo purposes
 * Provides sample Indonesian job listings
 */
object MockJobDataSource {
    
    private val mockJobs = listOf(
        Job(
            id = "1",
            title = "Software Engineer",
            company = "PT Teknologi Nusantara",
            location = "Jakarta",
            category = "IT",
            jobType = "Full-time",
            postedDate = "2025-01-10",
            description = "Kami mencari Software Engineer yang berpengalaman untuk bergabung dengan tim pengembangan kami. Anda akan bertanggung jawab untuk mengembangkan dan memelihara aplikasi web dan mobile yang inovatif.\n\nTanggung Jawab:\n• Mengembangkan aplikasi menggunakan teknologi modern\n• Berkolaborasi dengan tim desain dan produk\n• Melakukan code review dan testing\n• Optimasi performa aplikasi",
            qualifications = listOf(
                "Minimal S1 Teknik Informatika atau setara",
                "Pengalaman minimal 2 tahun di bidang software development",
                "Menguasai Kotlin, Java, atau Python",
                "Familiar dengan REST API dan database",
                "Kemampuan problem solving yang baik"
            ),
            salaryMin = 8000000,
            salaryMax = 15000000,
            sourceUrl = "https://karir.teknologinusantara.com/software-engineer"
        ),
        Job(
            id = "2",
            title = "UI/UX Designer",
            company = "Startup Kreatif Indonesia",
            location = "Bandung",
            category = "Design",
            jobType = "Full-time",
            postedDate = "2025-01-12",
            description = "Startup Kreatif Indonesia mencari UI/UX Designer berbakat untuk menciptakan pengalaman pengguna yang luar biasa untuk produk digital kami.\n\nTanggung Jawab:\n• Merancang wireframe, mockup, dan prototype\n• Melakukan user research dan usability testing\n• Berkolaborasi dengan tim development\n• Membuat design system yang konsisten",
            qualifications = listOf(
                "Pengalaman minimal 1 tahun sebagai UI/UX Designer",
                "Menguasai Figma, Sketch, atau Adobe XD",
                "Portfolio yang kuat",
                "Memahami prinsip-prinsip design thinking",
                "Kemampuan komunikasi yang baik"
            ),
            salaryMin = 6000000,
            salaryMax = 12000000,
            sourceUrl = "https://startupkreatif.co.id/careers/uiux-designer"
        ),
        Job(
            id = "3",
            title = "Digital Marketing Specialist",
            company = "PT Maju Digital",
            location = "Jakarta",
            category = "Marketing",
            jobType = "Full-time",
            postedDate = "2025-01-14",
            description = "Bergabunglah dengan tim marketing kami untuk mengembangkan strategi digital marketing yang efektif dan meningkatkan brand awareness perusahaan.\n\nTanggung Jawab:\n• Mengelola kampanye digital marketing\n• Analisis performa marketing campaign\n• Mengelola social media perusahaan\n• Membuat konten marketing yang menarik",
            qualifications = listOf(
                "Pengalaman minimal 2 tahun di digital marketing",
                "Menguasai Google Ads, Facebook Ads, dan SEO",
                "Familiar dengan analytics tools",
                "Kemampuan analitis yang kuat",
                "Kreatif dan up-to-date dengan tren digital"
            ),
            salaryMin = 7000000,
            salaryMax = 12000000,
            sourceUrl = "https://majudigital.co.id/karir"
        ),
        Job(
            id = "4",
            title = "Android Developer",
            company = "PT Aplikasi Indonesia",
            location = "Surabaya",
            category = "IT",
            jobType = "Full-time",
            postedDate = "2025-01-15",
            description = "Kami membutuhkan Android Developer yang passionate untuk mengembangkan aplikasi mobile yang digunakan jutaan pengguna di Indonesia.\n\nTanggung Jawab:\n• Mengembangkan aplikasi Android native\n• Implementasi fitur baru dan perbaikan bug\n• Optimasi performa aplikasi\n• Integrasi dengan backend API",
            qualifications = listOf(
                "Pengalaman minimal 2 tahun Android Development",
                "Menguasai Kotlin dan Java",
                "Familiar dengan MVVM Architecture",
                "Pengalaman dengan Retrofit, Room, dan Coroutines",
                "Pernah publish aplikasi di Play Store"
            ),
            salaryMin = 10000000,
            salaryMax = 18000000,
            sourceUrl = "https://aplikasiindonesia.com/career/android-dev"
        ),
        Job(
            id = "5",
            title = "Data Analyst",
            company = "PT Data Nusantara",
            location = "Jakarta",
            category = "IT",
            jobType = "Full-time",
            postedDate = "2025-01-13",
            description = "Bergabunglah sebagai Data Analyst untuk membantu perusahaan mengambil keputusan berbasis data yang akurat.\n\nTanggung Jawab:\n• Menganalisis data bisnis dan membuat laporan\n• Membuat dashboard dan visualisasi data\n• Identifikasi tren dan insight dari data\n• Kolaborasi dengan tim bisnis",
            qualifications = listOf(
                "Pengalaman minimal 1 tahun sebagai Data Analyst",
                "Menguasai SQL dan Excel tingkat lanjut",
                "Familiar dengan Python atau R",
                "Pengalaman dengan BI tools (Tableau, Power BI)",
                "Kemampuan presentasi yang baik"
            ),
            salaryMin = 8000000,
            salaryMax = 14000000,
            sourceUrl = "https://datanusantara.id/careers/data-analyst"
        ),
        Job(
            id = "6",
            title = "Content Writer",
            company = "Media Digital Indonesia",
            location = "Yogyakarta",
            category = "Marketing",
            jobType = "Full-time",
            postedDate = "2025-01-11",
            description = "Kami mencari Content Writer kreatif untuk menghasilkan konten berkualitas tinggi yang engaging dan informatif.\n\nTanggung Jawab:\n• Menulis artikel, blog post, dan copy marketing\n• Riset topik dan keyword\n• Optimasi konten untuk SEO\n• Editing dan proofreading",
            qualifications = listOf(
                "Pengalaman minimal 1 tahun sebagai Content Writer",
                "Kemampuan menulis dalam Bahasa Indonesia dan Inggris",
                "Familiar dengan SEO content writing",
                "Portfolio tulisan yang kuat",
                "Kreatif dan detail-oriented"
            ),
            salaryMin = 5000000,
            salaryMax = 8000000,
            sourceUrl = "https://mediadigitalindonesia.com/karir"
        ),
        Job(
            id = "7",
            title = "Graphic Designer",
            company = "Creative Agency Jakarta",
            location = "Jakarta",
            category = "Design",
            jobType = "Full-time",
            postedDate = "2025-01-09",
            description = "Creative Agency Jakarta membuka kesempatan untuk Graphic Designer yang kreatif dan inovatif.\n\nTanggung Jawab:\n• Membuat desain grafis untuk berbagai media\n• Desain branding dan identitas visual\n• Membuat materi promosi\n• Kolaborasi dengan tim copywriting",
            qualifications = listOf(
                "Pengalaman minimal 2 tahun sebagai Graphic Designer",
                "Menguasai Adobe Creative Suite",
                "Portfolio yang kuat dan beragam",
                "Kemampuan tipografi yang baik",
                "Dapat bekerja dengan deadline ketat"
            ),
            salaryMin = 6000000,
            salaryMax = 10000000,
            sourceUrl = "https://creativeagencyjakarta.com/jobs"
        ),
        Job(
            id = "8",
            title = "Backend Developer",
            company = "Fintech Indonesia",
            location = "Jakarta",
            category = "IT",
            jobType = "Full-time",
            postedDate = "2025-01-16",
            description = "Fintech Indonesia mencari Backend Developer untuk mengembangkan sistem yang scalable dan secure.\n\nTanggung Jawab:\n• Mengembangkan dan memelihara backend services\n• Desain dan implementasi API\n• Optimasi database dan performa sistem\n• Implementasi security best practices",
            qualifications = listOf(
                "Pengalaman minimal 3 tahun Backend Development",
                "Menguasai Node.js, Python, atau Go",
                "Pengalaman dengan microservices architecture",
                "Familiar dengan cloud services (AWS/GCP)",
                "Pengalaman di industri fintech menjadi nilai plus"
            ),
            salaryMin = 12000000,
            salaryMax = 25000000,
            sourceUrl = "https://fintechindonesia.co.id/careers"
        ),
        Job(
            id = "9",
            title = "Social Media Manager",
            company = "Brand Agency",
            location = "Bandung",
            category = "Marketing",
            jobType = "Full-time",
            postedDate = "2025-01-08",
            description = "Kelola dan kembangkan presence social media untuk berbagai brand klien kami.\n\nTanggung Jawab:\n• Mengelola akun social media multiple brands\n• Membuat content calendar dan strategi\n• Engagement dengan followers\n• Analisis dan reporting performa",
            qualifications = listOf(
                "Pengalaman minimal 2 tahun di social media management",
                "Menguasai berbagai platform social media",
                "Kemampuan copywriting yang baik",
                "Familiar dengan social media analytics",
                "Kreatif dan mengikuti tren terkini"
            ),
            salaryMin = 6000000,
            salaryMax = 10000000,
            sourceUrl = "https://brandagency.id/career"
        ),
        Job(
            id = "10",
            title = "Product Designer",
            company = "Tech Unicorn ID",
            location = "Jakarta",
            category = "Design",
            jobType = "Full-time",
            postedDate = "2025-01-17",
            description = "Bergabunglah dengan tim produk kami untuk mendesain pengalaman digital yang berdampak bagi jutaan pengguna.\n\nTanggung Jawab:\n• End-to-end product design\n• User research dan validation\n• Prototyping dan testing\n• Design system maintenance",
            qualifications = listOf(
                "Pengalaman minimal 3 tahun Product Design",
                "Strong portfolio dengan case studies",
                "Expert dalam Figma",
                "Pemahaman mendalam tentang user-centered design",
                "Kemampuan komunikasi dan presentasi yang excellent"
            ),
            salaryMin = 15000000,
            salaryMax = 30000000,
            sourceUrl = "https://techunicorn.id/careers/product-designer"
        ),
        Job(
            id = "11",
            title = "Customer Service Representative",
            company = "E-Commerce Indonesia",
            location = "Semarang",
            category = "Customer Service",
            jobType = "Full-time",
            postedDate = "2025-01-14",
            description = "Jadilah garda terdepan dalam memberikan pelayanan terbaik kepada pelanggan kami.\n\nTanggung Jawab:\n• Menangani pertanyaan dan keluhan pelanggan\n• Memberikan solusi yang tepat dan cepat\n• Dokumentasi interaksi pelanggan\n• Eskalasi masalah yang kompleks",
            qualifications = listOf(
                "Pendidikan minimal SMA/SMK",
                "Kemampuan komunikasi yang baik",
                "Sabar dan empati tinggi",
                "Familiar dengan komputer",
                "Bersedia bekerja shift"
            ),
            salaryMin = 4000000,
            salaryMax = 5500000,
            sourceUrl = "https://ecommerceindonesia.com/karir"
        ),
        Job(
            id = "12",
            title = "Accountant",
            company = "PT Finansial Sejahtera",
            location = "Jakarta",
            category = "Finance",
            jobType = "Full-time",
            postedDate = "2025-01-12",
            description = "Dibutuhkan Accountant untuk mengelola pembukuan dan laporan keuangan perusahaan.\n\nTanggung Jawab:\n• Membuat laporan keuangan bulanan\n• Rekonsiliasi bank dan pembukuan\n• Pengelolaan pajak perusahaan\n• Audit internal",
            qualifications = listOf(
                "S1 Akuntansi",
                "Pengalaman minimal 2 tahun",
                "Menguasai software akuntansi",
                "Familiar dengan perpajakan Indonesia",
                "Teliti dan detail-oriented"
            ),
            salaryMin = 7000000,
            salaryMax = 12000000,
            sourceUrl = "https://finansialsejahtera.co.id/karir"
        )
    )
    
    private val locations = listOf(
        "Semua Lokasi",
        "Jakarta",
        "Bandung",
        "Surabaya",
        "Yogyakarta",
        "Semarang",
        "Medan",
        "Makassar",
        "Bali"
    )
    
    private val categories = listOf(
        "Semua",
        "IT",
        "Design",
        "Marketing",
        "Finance",
        "Customer Service",
        "HR",
        "Sales"
    )
    
    fun getJobs(
        query: String? = null,
        location: String? = null,
        category: String? = null
    ): List<Job> {
        var filteredJobs = mockJobs
        
        // Filter by search query
        if (!query.isNullOrBlank()) {
            filteredJobs = filteredJobs.filter { job ->
                job.title.contains(query, ignoreCase = true) ||
                job.company.contains(query, ignoreCase = true) ||
                job.description.contains(query, ignoreCase = true)
            }
        }
        
        // Filter by location
        if (!location.isNullOrBlank() && location != "Semua Lokasi") {
            filteredJobs = filteredJobs.filter { job ->
                job.location.equals(location, ignoreCase = true)
            }
        }
        
        // Filter by category
        if (!category.isNullOrBlank() && category != "Semua") {
            filteredJobs = filteredJobs.filter { job ->
                job.category.equals(category, ignoreCase = true)
            }
        }
        
        return filteredJobs
    }
    
    fun getJobById(id: String): Job? {
        return mockJobs.find { it.id == id }
    }
    
    fun getLocations(): List<String> = locations
    
    fun getCategories(): List<String> = categories
}
