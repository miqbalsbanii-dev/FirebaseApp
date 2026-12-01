package id.ac.polbeng.depandienda.firebaseapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import id.ac.polbeng.depandienda.firebaseapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbRef: DatabaseReference
    private lateinit var employeeList: ArrayList<EmployeeModel>
    private var employeeListener: ValueEventListener? = null

    companion object {
        const val EXTRA_EMPLOYEE = "EXTRA_EMPLOYEE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbRef = FirebaseDatabase.getInstance().getReference("Employees")

        val layoutManager = LinearLayoutManager(this)
        binding.rvEmployee.layoutManager = layoutManager
        val itemDecoration = DividerItemDecoration(this, layoutManager.orientation)
        binding.rvEmployee.addItemDecoration(itemDecoration)

        employeeList = arrayListOf()

        getEmployeeList()

        binding.swipeRefresh.setOnRefreshListener {
            getEmployeeList()
        }

        binding.btnAddUser.setOnClickListener {
            val insertIntent = Intent(this, AddEmployeeActivity::class.java)
            startActivity(insertIntent)
        }
    }

    private fun getEmployeeList() {
        showLoading(true)
        employeeListener?.let { dbRef.removeEventListener(it) }
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                employeeList.clear()
                if (snapshot.exists()) {
                    for (empSnapshot in snapshot.children) {
                        val empData = empSnapshot.getValue(EmployeeModel::class.java)
                        if (empData != null) {
                            employeeList.add(empData)
                        }
                    }
                }
                setEmployeeData()
                showLoading(false)
            }

            override fun onCancelled(error: DatabaseError) {
                showLoading(false)
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT)
                    .show()
            }
        }
        employeeListener = listener
        dbRef.addValueEventListener(listener)
    }

    override fun onDestroy() {
        super.onDestroy()
        employeeListener?.let { dbRef.removeEventListener(it) }
    }

    private fun setEmployeeData() {
        val employeeAdapter = EmployeeAdapter(employeeList)
        binding.rvEmployee.adapter = employeeAdapter
        employeeAdapter.setOnItemClickCallback(object :
            EmployeeAdapter.OnItemClickCallback {
            override fun onItemClicked(data: EmployeeModel) {
                val json = Gson().toJson(data)
                val moveWithObjectIntent = Intent(
                    this@MainActivity,
                    EmployeeDetailActivity::class.java
                )
                moveWithObjectIntent.putExtra(EXTRA_EMPLOYEE, json)
                startActivity(moveWithObjectIntent)
            }
        })
    }

    private fun showLoading(isLoading: Boolean) {
        if (!binding.swipeRefresh.isRefreshing) {
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        if (!isLoading) {
            binding.swipeRefresh.isRefreshing = false
        }
    }
}
