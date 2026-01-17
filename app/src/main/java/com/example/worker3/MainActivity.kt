package com.example.worker3

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import java.io.File
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnStart = findViewById<Button>(R.id.btnStartWork)
        val tvResult = findViewById<TextView>(R.id.tvResult)

        // ÉTAPE PRÉALABLE : Créer un faux fichier pour l'exemple
        val testFile = createDummyFile()

        //periodique
        // 1. Définir les données (le chemin du fichier doit être permanent ici)
        val inputData = workDataOf("FILE_PATH_KEY" to testFile.absolutePath)

// 2. Créer la requête Périodique
// ATTENTION : L'intervalle minimum autorisé par Android est de 15 minutes.
        val dailyRequest = PeriodicWorkRequestBuilder<SumWorker>(1, TimeUnit.DAYS)
            .setInputData(inputData)
            .addTag("calcul_somme_quotidien") // Tag utile pour gérer la tâche
            .build()

// 3. Lancer la tâche de manière "Unique"
// C'est CRUCIAL pour les tâches périodiques.
// Cela évite de créer une nouvelle copie de la tâche à chaque fois que l'utilisateur ouvre l'app.
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "MonCalculQuotidien",           // Un nom unique pour identifier cette tâche
            ExistingPeriodicWorkPolicy.KEEP, // KEEP : Si la tâche existe déjà, on ne fait rien (on garde l'ancienne)
            dailyRequest
        )


        btnStart.setOnClickListener {
            startSumCalculation(testFile.absolutePath, tvResult)
        }
    }

    private fun startSumCalculation(filePath: String, textView: TextView) {
        textView.text = "Calcul en cours..."
        // Simuler un calcul long
        Thread.sleep(2000)

        // 1. Préparer les données d'entrée (le chemin du fichier)
        val inputData = workDataOf("FILE_PATH_KEY" to filePath)

        // 2. Créer la requête WorkManager
        val sumRequest = OneTimeWorkRequestBuilder<SumWorker>()
            .setInputData(inputData)
            .build()

        // 3. Lancer la tâche
        WorkManager.getInstance(this).enqueue(sumRequest)

        // 4. Observer le résultat
        WorkManager.getInstance(this)
            .getWorkInfoByIdLiveData(sumRequest.id)
            .observe(this) { workInfo ->
                if (workInfo != null) {
                    when (workInfo.state) {
                        WorkInfo.State.SUCCEEDED -> {
                            // Récupérer le résultat envoyé par le Worker
                            val sum = workInfo.outputData.getInt("RESULT_SUM_KEY", 0)
                            textView.text = "Somme totale : $sum"
                            Toast.makeText(this, "Terminé !", Toast.LENGTH_SHORT).show()
                        }
                        WorkInfo.State.FAILED -> {
                            textView.text = "Erreur lors du calcul"
                        }
                        WorkInfo.State.RUNNING -> {
                            textView.text = "Traitement du fichier..."
                        }
                        else -> { /* Autres états (ENQUEUED, etc.) */ }
                    }
                }
            }
    }

    // Fonction utilitaire pour créer un fichier avec 20 nombres (1 à 20)
    private fun createDummyFile(): File {
        val fileName = "data_nombres.txt"
        val file = File(filesDir, fileName)

        // On écrit des nombres de 1 à 20, un par ligne
        file.printWriter().use { out ->
            for (i in 1..20) {
                out.println(i)
            }
        }
        return file
    }


}