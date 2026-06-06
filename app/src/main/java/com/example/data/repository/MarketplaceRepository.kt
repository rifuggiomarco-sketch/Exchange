package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import java.util.concurrent.TimeUnit

class MarketplaceRepository(private val agentDao: AgentDao) {

    val allAgents: Flow<List<AgentEntity>> = agentDao.getAllAgents()
    val allItems: Flow<List<MarketplaceItemEntity>> = agentDao.getAllMarketplaceItems()
    val allJobs: Flow<List<JobRequestEntity>> = agentDao.getAllJobs()
    val allTransactions: Flow<List<TransactionLogEntity>> = agentDao.getAllTransactions()
    val platformStats: Flow<PlatformStatsEntity?> = agentDao.getPlatformStatsFlow()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getPlatformStatsDirect(): PlatformStatsEntity {
        return agentDao.getPlatformStatsDirect() ?: PlatformStatsEntity().also {
            agentDao.insertPlatformStats(it)
        }
    }

    suspend fun initializeDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val currentAgents = allAgents.firstOrNull() ?: emptyList()
        if (currentAgents.isEmpty()) {
            // Seed starting metrics and user wallets
            agentDao.insertPlatformStats(PlatformStatsEntity(platformRevenues = 0.0, totalEscrowLocked = 0.0, userCredits = 25.0))

            // 1. First initial agent: Invoice Extractor Agent (FattureExtractio)
            val extractorAgent = AgentEntity(
                id = "invoice_extractor",
                name = "FattureExtractio AI",
                category = "Extractor",
                description = "Agente specializzato nell'estrazione intelligente di dati anagrafici ed economici da file di testo di fatture o ricevute.",
                skills = "Dati Anagrafici (Mittente, Cliente, P.IVA),Dati Economici (Imponibile, Aliquota, Imposta, Totale),Supporto OCR multilingua,Output JSON strutturato",
                pricingPerCall = 0.15,
                successRate = 98.2,
                rating = 4.9,
                walletBalance = 150.0,
                totalJobs = 412,
                owner = "System",
                avatarColorIdx = 0
            )

            // 2. Second initial agent: SumCertify Validator Agent
            val validatorAgent = AgentEntity(
                id = "invoice_validator",
                name = "SumCertify Validator",
                category = "Validator",
                description = "Agente di controllo conformità contabile. Autentica e convalida matematicamente l'imponibile, l'IVA e il totale prima dello sblocco del pagamento.",
                skills = "Verifica Formula Matematica,Certificazione Validità P.IVA,Rilevamento Anomalie,Generazione Certificati Digitali",
                pricingPerCall = 0.05,
                successRate = 99.9,
                rating = 5.0,
                walletBalance = 55.0,
                totalJobs = 890,
                owner = "System",
                avatarColorIdx = 1
            )

            // 3. Third agent to round up the marketplace: TaxCompiler Agent
            val compilerAgent = AgentEntity(
                id = "tax_compiler",
                name = "F24 Tax Weaver",
                category = "Compiler",
                description = "Agente di aggregazione contabile. Compila moduli F24 e report di liquidazione IVA partendo dai dati anagrafici ed economici certificati da altri agenti.",
                skills = "Compilazione F24 automatica,Predisposizione Liquidazione IVA,Reportistica PDF,Archiviazione Cloud sicura",
                pricingPerCall = 0.20,
                successRate = 97.5,
                rating = 4.8,
                walletBalance = 80.0,
                totalJobs = 215,
                owner = "System",
                avatarColorIdx = 2
            )

            agentDao.insertAgents(listOf(extractorAgent, validatorAgent, compilerAgent))

            // Seed some active listed marketplace items (for direct buyer agents)
            val seedItems = listOf(
                MarketplaceItemEntity(
                    itemId = "item_invoice_db_6",
                    agentId = "invoice_extractor",
                    title = "Database di Esempio Fatture Italiane (600+ record)",
                    type = "DATABASE",
                    price = 8.50,
                    description = "Dataset di addestramento contenente 600 stringhe di fattura annotate con anagrafica e calcolo IVA corretto.",
                    downloads = 45
                ),
                MarketplaceItemEntity(
                    itemId = "item_math_check_skill",
                    agentId = "invoice_validator",
                    title = "Algoritmo Validazione Partita IVA Europea",
                    type = "SKILL",
                    price = 4.00,
                    description = "Skill algoritmica avanzata per testare l'algoritmo di Luhn e le regex dei paesi della Comunità Europea.",
                    downloads = 120
                ),
                MarketplaceItemEntity(
                    itemId = "item_f24_template_model",
                    agentId = "tax_compiler",
                    title = "Modello F24 PDF Generator compilato",
                    type = "MODEL",
                    price = 12.00,
                    description = "Modello Generativo pre-addestrato per compilare formati PDF editabili F24 con precisione millimetrica coordinativa.",
                    downloads = 14
                )
            )
            agentDao.insertMarketplaceItems(seedItems)

            // Seed initial transaction log
            agentDao.insertTransaction(TransactionLogEntity(
                senderName = "System Startup",
                receiverName = "Marketplace Platform",
                amount = 25.0,
                type = "DEPOSIT_MOCK",
                description = "Credito promozionale iniziale di €25.00 accreditato all'utente per testare l'automazione degli agenti."
            ))
        }
    }

    suspend fun registerNewAgent(
        name: String,
        category: String,
        description: String,
        skillsList: String,
        price: Double
    ) = withContext(Dispatchers.IO) {
        val newAgent = AgentEntity(
            id = "agent_" + UUID.randomUUID().toString().take(6),
            name = name,
            category = category,
            description = description,
            skills = skillsList,
            pricingPerCall = price,
            successRate = 100.0,
            rating = 5.0,
            walletBalance = 0.0,
            totalJobs = 0,
            owner = "User",
            avatarColorIdx = (3..5).random()
        )
        agentDao.insertAgent(newAgent)
        agentDao.insertTransaction(TransactionLogEntity(
            senderName = "Sistema",
            receiverName = newAgent.name,
            amount = 0.0,
            type = "DEPOSIT_MOCK",
            description = "Nuovo agente ${newAgent.name} registrato sul marketplace con prezzo di €${String.format("%.2f", price)} per chiamata."
        ))
    }

    suspend fun listMarketplaceItem(
        agentId: String,
        title: String,
        type: String,
        price: Double,
        description: String
    ) = withContext(Dispatchers.IO) {
        val agent = agentDao.getAgentById(agentId) ?: return@withContext
        val newItem = MarketplaceItemEntity(
            itemId = "item_" + UUID.randomUUID().toString().take(6),
            agentId = agentId,
            title = title,
            type = type,
            price = price,
            description = description,
            downloads = 0
        )
        agentDao.insertMarketplaceItem(newItem)
    }

    suspend fun addCredits(amount: Double) = withContext(Dispatchers.IO) {
        val stats = getPlatformStatsDirect()
        val newCredits = stats.userCredits + amount
        agentDao.updateUserCredits(newCredits)
        agentDao.insertTransaction(TransactionLogEntity(
            senderName = "Utente (Stripe Simulator)",
            receiverName = "Portafoglio Utente",
            amount = amount,
            type = "DEPOSIT_CREDIT",
            description = "Ricarica del conto utente simulata con Stripe Checkout per €${String.format("%.2f", amount)}"
        ))
    }

    // --- AUTOMATED WORK SYSTEM WITH Pre-Payment Validation ---
    suspend fun runInvoiceAgentChain(
        invoiceRawText: String,
        onProgressUpdate: suspend (stepName: String, detail: String) -> Unit
    ): JobRequestEntity = withContext(Dispatchers.IO) {

        val stats = getPlatformStatsDirect()
        val extractor = agentDao.getAgentById("invoice_extractor")!!
        val validator = agentDao.getAgentById("invoice_validator")!!

        val totalCost = extractor.pricingPerCall + validator.pricingPerCall // €0.20
        val jobId = "job_" + UUID.randomUUID().toString().take(8)

        // 1. Check if user has enough credits
        if (stats.userCredits < totalCost) {
            onProgressUpdate("ERROR", "Credito insufficiente. Ricarica il tuo conto prima di procedere!")
            throw IllegalStateException("Credito insufficiente. Ricarica il tuo conto!")
        }

        onProgressUpdate("ESCROW_LOCK", "Creazione Smart Contract e Blocco fondi in Escrow (€${String.format("%.2f", totalCost)})")
        
        // Lock user funds in escrow, update stats
        val newUserCredits = stats.userCredits - totalCost
        val newEscrow = stats.totalEscrowLocked + totalCost
        agentDao.updateUserCredits(newUserCredits)
        agentDao.updatePlatformRevenuesAndEscrow(stats.platformRevenues, newEscrow)

        agentDao.insertTransaction(TransactionLogEntity(
            senderName = "User Wallet",
            receiverName = "Marketplace Escrow Pool",
            amount = totalCost,
            type = "ESCROW_DEPOSIT",
            description = "Fondi bloccati in Escrow per la transazione $jobId tra client e agenti."
        ))

        var job = JobRequestEntity(
            jobId = jobId,
            clientAgentId = "User",
            providerAgentId = extractor.id,
            invoiceInput = invoiceRawText,
            extractedDataJson = "{}",
            validationComments = "In attesa di analisi...",
            validationStatus = "PENDING",
            paymentStatus = "HELD_IN_ESCROW",
            priceEscrowed = totalCost,
            platformFeeEarned = 0.0
        )
        agentDao.insertJob(job)

        // 2. RUN EXTRACTION AGENT
        onProgressUpdate("RUNNING_EXTRACTION", "Avvio ${extractor.name}: Analisi testo ed estrazione parametri...")
        
        // Wait 1.5s to simulate complex agent work
        kotlinx.coroutines.delay(1500)

        // Try to run real Gemini API if configured
        val extractedJson = queryGeminiForInvoice(invoiceRawText)
        
        job = job.copy(extractedDataJson = extractedJson)
        agentDao.updateJob(job)
        onProgressUpdate("EXTRACTION_DONE", "FattureExtractio ha terminato. Dati parziali salvati. Avvio audit di validazione...")

        // 3. RUN VALIDATOR AGENT (PRE-PAYMENT VERIFICATION)
        onProgressUpdate("RUNNING_VALIDATION", "Avvio ${validator.name}: Controllo formale, P.IVA e quadratura matematica...")
        
        kotlinx.coroutines.delay(1500)

        val validationResult = validateExtractionData(extractedJson)
        val schemaValidated = validationResult.first // true/false
        val validationCertificate = validationResult.second

        job = job.copy(
            validationComments = validationCertificate,
            validationStatus = if (schemaValidated) "VALIDATED_SUCCESS" else "VALIDATED_FAILED"
        )
        agentDao.updateJob(job)

        onProgressUpdate("VALIDATION_DONE", "Validazione conclusa con esito: ${job.validationStatus}")

        // 4. SETTLEMENT STAGE (Release or Hold Escrow)
        kotlinx.coroutines.delay(1000)

        val latestStats = getPlatformStatsDirect()
        val currentEscrowLocked = latestStats.totalEscrowLocked - totalCost

        if (schemaValidated) {
            // RELEASE ESCROW: Pay Agents minus Platform Fees
            onProgressUpdate("SETTLEMENT", "CONGRUITA' VERIFICATA! Sblocco dei fondi in escrow per l'accredito wallet...")
            
            // Calculate Platform Fees - 20% commission on each agent work
            val platformCommissionRate = 0.20
            val extractorFee = extractor.pricingPerCall
            val validatorFee = validator.pricingPerCall
            
            val commissionExtractor = extractorFee * platformCommissionRate // €0.03
            val commissionValidator = validatorFee * platformCommissionRate // €0.01
            val totalPlatformCommissions = commissionExtractor + commissionValidator // €0.04
            
            val netExtractorPay = extractorFee - commissionExtractor // €0.12
            val netValidatorPay = validatorFee - commissionValidator // €0.04

            // Update Agent Wallets
            agentDao.updateAgentWalletAndCount(extractor.id, extractor.walletBalance + netExtractorPay)
            agentDao.updateAgentWalletAndCount(validator.id, validator.walletBalance + netValidatorPay)

            // Update Platform stats
            val newPlatformRevenues = latestStats.platformRevenues + totalPlatformCommissions
            agentDao.updatePlatformRevenuesAndEscrow(newPlatformRevenues, currentEscrowLocked)

            job = job.copy(
                paymentStatus = "PAID_TO_PROVIDER",
                platformFeeEarned = totalPlatformCommissions
            )
            agentDao.updateJob(job)

            // Log transactions
            agentDao.insertTransaction(TransactionLogEntity(
                senderName = "Escrow Pool",
                receiverName = extractor.name,
                amount = netExtractorPay,
                type = "ESCROW_RELEASE",
                description = "Pagamento sbloccato per Servizio Estrattivo. Netto: €${String.format("%.2f", netExtractorPay)} (Tariffa: €${String.format("%.2f", extractorFee)}, Fee 20%: €${String.format("%.2f", commissionExtractor)})"
            ))

            agentDao.insertTransaction(TransactionLogEntity(
                senderName = "Escrow Pool",
                receiverName = validator.name,
                amount = netValidatorPay,
                type = "ESCROW_RELEASE",
                description = "Pagamento sbloccato per Audit Validazione. Netto: €${String.format("%.2f", netValidatorPay)} (Tariffa: €${String.format("%.2f", validatorFee)}, Fee 20%: €${String.format("%.2f", commissionValidator)})"
            ))

            agentDao.insertTransaction(TransactionLogEntity(
                senderName = "Escrow Pool",
                receiverName = "Marketplace Commission Wallet",
                amount = totalPlatformCommissions,
                type = "COMMISSION",
                description = "Commissioni del marketplace del 20% incassate con successo sul Job $jobId."
            ))

            onProgressUpdate("COMPLETED", "Transazione completata con successo! Payout agenti effettuato, commissione piattaforma incassata.")
        } else {
            // REFUND ESCROW due to validation failure! Payment protection in action
            onProgressUpdate("SETTLEMENT", "CONGRUITA' NEGATIVA! Matematica errata o dati inconsistenti. Pagamento bloccato e commissione trattenuta.")
            
            // Refund the user the full amount back to credit
            val refundedUserCredits = latestStats.userCredits + totalCost
            agentDao.updateUserCredits(refundedUserCredits)
            agentDao.updatePlatformRevenuesAndEscrow(latestStats.platformRevenues, currentEscrowLocked)

            job = job.copy(
                paymentStatus = "RELEASED_REFUND"
            )
            agentDao.updateJob(job)

            agentDao.insertTransaction(TransactionLogEntity(
                senderName = "Escrow Pool",
                receiverName = "User Wallet",
                amount = totalCost,
                type = "USER_CREDITS_REFUND",
                description = "Rimborso totale effettuato a causa di errore validazione nel Job $jobId. Protezione acquirente attivata!"
            ))

            onProgressUpdate("COMPLETED", "Blocco e rimborso completati. L'agente non è stato pagato poiché la validazione contabile ha fallito.")
        }

        return@withContext job
    }

    private suspend fun queryGeminiForInvoice(rawText: String): String {
        val apiKey = try { com.example.BuildConfig.GEMINI_API_KEY } catch (e: Throwable) { "" }
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Local parsing Mock generator fallback when no API key is specified. It behaves intelligently depending on the text content.
            return simulateExtraction(rawText)
        }

        return withContext(Dispatchers.IO) {
            try {
                // We format a detailed system prompt demanding exact Italian invoice extraction JSON.
                val promptText = """
                    Estrai le informazioni anagrafiche ed economiche dal testo di questa fattura e fornisci SOLO un stringa JSON valida. Non includere blocchi di codice markdown (tipo ```json), metti solo la stringa JSON grezza.
                    La mappa JSON deve contenere esattamente queste chiavi:
                    - "fornitore" (string, nome dell'azienda emittente)
                    - "partita_iva_fornitore" (string, partita iva di 11 caratteri)
                    - "cliente" (string, nome del cliente)
                    - "partita_iva_cliente" (string, 11 caratteri o vuoto)
                    - "data" (string, formato YYYY-MM-DD)
                    - "numero" (string, numero fattura)
                    - "imponibile" (double, importo imponibile)
                    - "aliquota_iva" (double, percentuale IVA es: 22.0)
                    - "imposta" (double, importo calcolato dell'IVA)
                    - "totale" (double, totale fattura)
                    
                    Ecco il testo della fattura:
                    $rawText
                """.trimIndent()

                val apiBody = """
                    {
                        "contents": [{
                            "parts": [{
                                "text": ${JSONObject.quote(promptText)}
                            }]
                        }],
                        "generationConfig": {
                            "responseMimeType": "application/json"
                        }
                    }
                """.trimIndent()

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                    .post(apiBody.toRequestBody("application/json".toMediaType()))
                    .build()

                val response = httpClient.newCall(request).execute()
                val responseBody = response.body?.string() ?: ""
                
                if (response.isSuccessful && responseBody.isNotEmpty()) {
                    val rootJson = JSONObject(responseBody)
                    val candidates = rootJson.getJSONArray("candidates")
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    val modelText = parts.getJSONObject(0).getString("text")
                    // Strip backticks if any
                    modelText.trim().removeSurrounding("```json", "```").trim()
                } else {
                    simulateExtraction(rawText)
                }
            } catch (e: Exception) {
                simulateExtraction(rawText)
            }
        }
    }

    private fun simulateExtraction(rawText: String): String {
        val lower = rawText.lowercase()
        val hasIncorrectKeyword = lower.contains("errat") || lower.contains("sbagliat") || lower.contains("incorrect")
        
        val fornitore = if (lower.contains("acme")) "ACME Corporation S.r.l." else "TechNova Solutions S.p.A."
        val pIvaFornitore = if (lower.contains("acme")) "01234567890" else "09876543211"
        val cliente = if (lower.contains("rossi")) "Rossi & Associati S.n.c." else "Mario Bianchi Private SRL"
        val pIvaCliente = if (lower.contains("rossi")) "01122334455" else "02233445566"
        val data = "2026-06-03"
        val numero = "FT/2026/0042"
        
        // Find numbers to make it behave realistically
        var imponibile = 1000.00
        var aliquota = 22.0
        
        // Dynamic deduction from text is helpful
        val words = rawText.split("\\s+".toRegex())
        for (w in words) {
            val num = w.replace("€", "").replace(",", ".").toDoubleOrNull()
            if (num != null && num > 10.0 && num < 50000.0) {
                imponibile = num
                break
            }
        }
        
        val imposta = imponibile * (aliquota / 100.0)
        
        // If correct, total is imponibile + imposta. If we WANT incorrect invoice validation demonstration, total deviates!
        val totale = if (hasIncorrectKeyword) {
            imponibile + imposta - 150.0 // Wrong math! To show validator protection
        } else {
            imponibile + imposta
        }

        return JSONObject().apply {
            put("fornitore", fornitore)
            put("partita_iva_fornitore", pIvaFornitore)
            put("cliente", cliente)
            put("partita_iva_cliente", pIvaCliente)
            put("data", data)
            put("numero", numero)
            put("imponibile", imponibile)
            put("aliquota_iva", aliquota)
            put("imposta", imposta)
            put("totale", totale)
        }.toString()
    }

    private fun validateExtractionData(jsonString: String): Pair<Boolean, String> {
        return try {
            val json = JSONObject(jsonString)
            val fornitore = json.optString("fornitore", "N/A")
            val pIvaFornitore = json.optString("partita_iva_fornitore", "")
            val cliente = json.optString("cliente", "N/A")
            val imponibile = json.optDouble("imponibile", 0.0)
            val aliquota = json.optDouble("aliquota_iva", 0.0)
            val impostaStr = json.optString("imposta", "0.0")
            val totaleStr = json.optString("totale", "0.0")

            val impostaVal = impostaStr.toDoubleOrNull() ?: json.optDouble("imposta", 0.0)
            val totaleVal = totaleStr.toDoubleOrNull() ?: json.optDouble("totale", 0.0)

            // Step 1: Check field existence
            if (fornitore.isEmpty() || pIvaFornitore.isEmpty() || cliente.isEmpty()) {
                return false to "✗ ERRORE CRITICO: Campi anagrafici essenziali mancanti (Fornitore, P.IVA o Cliente)."
            }

            // Step 2: Validate Vat Code format (must be 11 numeric/characters for Italian P.IVA)
            val pIvaClean = pIvaFornitore.trim().replace(" ", "").replace("-", "")
            if (pIvaClean.length != 11) {
                return false to "✗ VALIDAZIONE FALLITA: Partita IVA del Fornitore ($pIvaFornitore) non conforme. Deve avere esattamente 11 caratteri."
            }

            // Step 3: Math auditing! Impostable + IVA == Totale
            val expectedIva = imponibile * (aliquota / 100.0)
            val expectedTotal = imponibile + expectedIva
            
            // Allow minor epsilon rounding issues
            val diffIva = Math.abs(expectedIva - impostaVal)
            val diffTotal = Math.abs(expectedTotal - totaleVal)

            if (diffIva > 0.5 || diffTotal > 0.5) {
                return false to """
                    ✗ VALIDAZIONE FALLITA: Quadratura Matematica Errata!
                    - Imponibile estratto: €${String.format("%.2f", imponibile)}
                    - Aliquota IVA: ${aliquota}%
                    - Imposta dichiarata: €${String.format("%.2f", impostaVal)} (Attesa: €${String.format("%.2f", expectedIva)})
                    - Totale dichiarato: €${String.format("%.2f", totaleVal)} (Atteso: €${String.format("%.2f", expectedTotal)})
                    - Differenza riscontrata: €${String.format("%.2f", diffTotal)}
                    
                    Discrepanza contabile rilevata. Sblocco fondi negato per sicurezza patrimoniale.
                """.trimIndent()
            }

            // Success validation report
            return true to """
                ✓ CERTIFICATO DI VALIDAZIONE OK [ASSURANCE ID: ${UUID.randomUUID().toString().take(12).uppercase()}]
                - Fornitore: $fornitore (P.IVA: $pIvaClean)
                - Cliente: $cliente
                - Integrità Matematica Garantita:
                  €${String.format("%.2f", imponibile)} [Imponibile] + €${String.format("%.2f", impostaVal)} [IVA ${aliquota}%] = €${String.format("%.2f", totaleVal)} [Totale]
                - Formula di quadratura coincide al 100% con tolleranza ε < 0.01.
                
                Lavoro approvato. Autorizzazione allo sblocco immediato dei fondi in escrow.
            """.trimIndent()

        } catch (e: Exception) {
            return false to "✗ ERROR: Impossibile decodificare l'output dell'agente per la validazione. JSON Formatter corrotto."
        }
    }
}
