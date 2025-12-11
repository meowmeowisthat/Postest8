package com.sucy.mytodoapp

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object FirebaseHelper {
    private val db = FirebaseFirestore.getInstance()
    private val col = db.collection("tasks")

    fun getTasksQuery(): Query {
        return col.orderBy("completed", Query.Direction.ASCENDING)
            .orderBy("createdAt", Query.Direction.DESCENDING)
    }

    fun addTask(task: Task, onSuccess: ()->Unit, onError:(Exception)->Unit) {
        val docRef = col.document()
        task.id = docRef.id
        docRef.set(task)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun updateTask(task: Task, onSuccess:()->Unit, onError:(Exception)->Unit) {
        if (task.id.isEmpty()) return
        col.document(task.id).set(task)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun deleteTask(id: String, onSuccess:()->Unit, onError:(Exception)->Unit) {
        col.document(id).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }
}
