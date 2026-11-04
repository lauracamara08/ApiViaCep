package com.example.apiviacep

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.apiviacep.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://viacep.com.br/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val viaCepService = retrofit.create(ViaCepService::class.java)

        binding.pgBuscar.visibility = View.GONE
        binding.llResultado.visibility = View.GONE

        binding.btBuscar.setOnClickListener { view ->
            val cep = binding.tietCep.text.toString()
            var erroValidacao = false
            if (cep.isBlank() || cep.length !=8){
                binding.tilCep.error = "Digite um CEP válido!"
                erroValidacao = true
            }else binding.tilCep.error = ""

            if (!erroValidacao){
                binding.pgBuscar.visibility = View.VISIBLE
                binding.llResultado.visibility = View.GONE

                lifecycleScope.launch {
                    try {
                        val retorno = viaCepService.buscarCep(cep)
                        if (retorno.isSuccessful){
                            val endereco = retorno.body()
                            if (endereco != null && !endereco.erro){
                                binding.tvLogradouro.text = endereco.logradouro
                                binding.tvBairro.text = endereco.bairro
                                binding.tvCidadeUF.text = "${endereco.localidade} / ${endereco.uf}"
                                binding.llResultado.visibility = View.VISIBLE
                            }else{
                                Snackbar.make(
                                    view,
                                    "Erro na busca do CEP. Verifique os números digitados!",
                                    Snackbar.LENGTH_LONG
                                )
                                    .setBackgroundTint(Color.RED)
                                    .setTextColor(Color.WHITE)
                                    .show()

                            }
                        }
                    } catch (e: Exception){
                        Snackbar.make(
                            view,
                            "Erro de comunicação com o servidor. Tente novamente mais tarde!",
                            Snackbar.LENGTH_LONG
                        )
                            .setBackgroundTint(Color.RED)
                            .setTextColor(Color.WHITE)
                            .show()
                    }
                    binding.pgBuscar.visibility = View.GONE
                }
            }
        }
    }
}