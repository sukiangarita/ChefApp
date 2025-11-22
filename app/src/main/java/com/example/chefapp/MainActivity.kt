package com.example.chefapp

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.chefapp.databinding.ActivityMainBinding
import com.example.chefapp.model.MealsResponse
import com.example.chefapp.network.ReccetasService
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: RecetaListAdapter
    private lateinit var binding: ActivityMainBinding
    private lateinit var service: ReccetasService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAdapter()
        setupRecyclerView()
        setupRetrofit()

        //  Primera carga híbrida
        loadRecetasHybrid()
    }

    override fun onResume() {
        super.onResume()
        //  Solo recarga si el adapter está vacío
        if (adapter.itemCount == 0) {
            loadRecetasHybrid()
        }
    }


    // Configuración inicial

    private fun setupAdapter() {
        adapter = RecetaListAdapter { receta ->
            val intent = Intent(this, RecetaDetailActivity::class.java)
            intent.putExtra("receta", receta)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerview.apply {
            layoutManager = StaggeredGridLayoutManager(3, RecyclerView.VERTICAL)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupRetrofit() {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.BASE_URL) //  https://www.themealdb.com/api/json/v1/1/
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        service = retrofit.create(ReccetasService::class.java)
    }


    // Método híbrido

    private fun loadRecetasHybrid() {
        if (hasInternetConnection(this)) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val response = service.getMeals("a")
                    val recetas = response.meals ?: emptyList()

                    withContext(Dispatchers.Main) {
                        if (recetas.isNotEmpty()) {
                            adapter.submitList(recetas)
                            Log.d("MainActivity", "Recetas cargadas desde API: ${recetas.size}")
                        } else {
                            // Fallback local si la API devuelve vacío
                            loadRecetasFromAssets()
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MainActivity", "Error API: ${e.message}", e)
                    withContext(Dispatchers.Main) {
                        // Fallback local en caso de error
                        loadRecetasFromAssets()
                    }
                }
            }
        } else {
            // Sin internet → carga local
            loadRecetasFromAssets()
        }
    }


    // Carga local desde assets

    private fun loadRecetasFromAssets() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val jsonString = assets.open("recetas.json").bufferedReader().use { it.readText() }
                val gson = Gson()
                val response = gson.fromJson(jsonString, MealsResponse::class.java)

                withContext(Dispatchers.Main) {
                    val recetas = response.meals ?: emptyList()
                    adapter.submitList(recetas)
                    Log.d("MainActivity", "Recetas cargadas desde assets: ${recetas.size}")
                    Toast.makeText(
                        this@MainActivity,
                        "Cargadas ${recetas.size} recetas desde local",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error leyendo JSON: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Error cargando datos locales",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    // Verificación de conexión

    private fun hasInternetConnection(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}