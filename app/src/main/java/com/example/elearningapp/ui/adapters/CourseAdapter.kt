package com.example.elearningapp.ui.adapters

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.elearningapp.databinding.ItemCourseBinding
import com.example.elearningapp.model.Course

class CourseAdapter(private val clickListener: OnCourseClickListener) :
    RecyclerView.Adapter<CourseAdapter.ViewHolder>() {

    private var courses: List<Course> = ArrayList()

    interface OnCourseClickListener {
        fun onCourseClick(course: Course)
    }

    fun setCourses(courses: List<Course>?) {
        this.courses = courses ?: ArrayList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCourseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val course = courses[position]
        holder.bind(course, clickListener)
    }

    override fun getItemCount(): Int {
        return courses.size
    }

    class ViewHolder(private val binding: ItemCourseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(course: Course, listener: OnCourseClickListener?) {
            binding.courseTitle.text = course.title
            binding.courseCat.text = course.category.uppercase()
            binding.courseDuration.text = course.duration
            binding.courseInstructor.text = course.instructor.split(",")[0]

            // Draw a beautiful custom gradient color background programmatically for thumbnails
            val startColor = if (course.id.contains("kotlin")) 0xFF6366F1.toInt() else 0xFFEC4899.toInt()
            val endColor = if (course.id.contains("kotlin")) 0xFF38BDF8.toInt() else 0xFF6366F1.toInt()
            val gd = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(startColor, endColor)
            )
            gd.cornerRadius = 24f // 8dp
            binding.courseColorBlock.background = gd

            itemView.setOnClickListener {
                listener?.onCourseClick(course)
            }
        }
    }
}
