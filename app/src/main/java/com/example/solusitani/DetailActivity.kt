package com.example.solusitani

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailActivity : AppCompatActivity() {

    private val api by lazy { ApiRetrofit().endpoint }
    private val inama by lazy {intent.getStringExtra("nama")}
    private lateinit var listData: RecyclerView
    private lateinit var dataAdapter: DataAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        setupList()

        
    }

    override fun onStart() {
        super.onStart()
        getData()
    }

    private fun setupList() {
        listData = findViewById(R.id.list_data)
        dataAdapter = DataAdapter(arrayListOf())
        listData.adapter = dataAdapter

    }
    private fun getData(){
        api.getData(inama).enqueue(object : Callback<DataModel> {
            override fun onResponse(call: Call<DataModel>, response: Response<DataModel>) {
                if (response.isSuccessful) {
                    Log.e("DetailActivity", response.toString())
                    val dataList: List<DataModel.Data> = response.body()!!.datas;
                    dataAdapter.setData( dataList )
                }
            }

            override fun onFailure(call: Call<DataModel>, t: Throwable) {
                Log.e("DetailActivity", t.toString())
            }
        })
    }
}