package com.example.elearningapp.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.elearningapp.databinding.ItemLessonBinding
import com.example.elearningapp.model.Lesson

class LessonAdapter(private val clickListener: OnLessonClickInterface) :
    RecyclerView.Adapter<LessonAdapter.ViewHolder>() {

    private var lessons: List<Lesson> = ArrayList()
    private var completedLessonIds: Set<String>? = null

    interface OnLessonClickInterface {
        fun onLessonClick(lesson: Lesson)
    }

    fun setLessons(lessons: List<Lesson>?, completedLessonIds: Set<String>?) {
        this.lessons = lessons ?: ArrayList()
        this.completedLessonIds = completedLessonIds
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLessonBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lesson = lessons[position]
        val isCompleted = completedLessonIds?.contains(lesson.id) == true
        holder.bind(lesson, isCompleted, clickListener)
    }

    override fun getItemCount(): Int {
        return lessons.size
    }

    class ViewHolder(private val binding: ItemLessonBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(lesson: Lesson, isCompleted: Boolean, listener: OnLessonClickInterface?) {
            binding.lessonTitle.text = lesson.title
            binding.lessonDuration.text = lesson.duration

            if (isCompleted) {
                binding.lessonStatus.setImageResource(android.R.drawable.checkbox_on_background)
                binding.lessonStatus.setColorFilter(0xFF10B981.toInt()) // AccentGreen
            } else {
                binding.lessonStatus.setImageResource(android.R.drawable.checkbox_off_background)
                binding.lessonStatus.setColorFilter(0xFF475569.toInt()) // Off slate
            }

            itemView.setOnClickListener {
                listener?.onLessonClick(lesson)
            }
        }
    }
}
