package com.example.worker3

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File

class SumWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            Log.d("WorkManager", "Le calcul périodique a commencé !")
            // ... reste du code ...
            // 1. Récupérer le chemin du fichier envoyé depuis l'Activity
            val filePath = inputData.getString("FILE_PATH_KEY") ?: return Result.failure()
            val file = File(filePath)

            if (!file.exists()) return Result.failure()

            // 2. Lire le fichier et calculer la somme
            // useLines est efficace pour ne pas charger tout le fichier en mémoire d'un coup
            var totalSum = 0


            // On lit ligne par ligne
            file.forEachLine { line ->
                // On convertit la ligne en entier (0 si ce n'est pas un nombre valide)
                val number = line.trim().toIntOrNull() ?: 0
                totalSum += number
            }

            // Simuler un calcul long
            Thread.sleep(2000)
            // 3. Préparer le résultat à renvoyer
            val outputData = workDataOf("RESULT_SUM_KEY" to totalSum)

            // 4. Succès avec les données
            Result.success(outputData)

        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}