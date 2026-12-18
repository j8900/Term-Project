package com.example.termp.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.example.termp.MainActivity
import com.example.termp.MyDatabaseHelper
import com.example.termp.R
import com.example.termp.databinding.FragmentMypageBinding
import com.google.firebase.auth.FirebaseAuth

class MypageFragment : Fragment() {
    private lateinit var binding: FragmentMypageBinding
    private lateinit var dbHelper: MyDatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_mypage, container, false)
        dbHelper = MyDatabaseHelper(requireContext())

        val anon = dbHelper.currentNickname()
        if (!anon) {
            binding.nicknameCheck.isEnabled = true // 수정 필요 (false)
            binding.modifyBtn.isEnabled = true // 수정 필요 (false)
        }

        binding.nicknameCheck.setOnClickListener {
            val nickname = binding.nickname.text.toString()

            if (nickname.isEmpty()) {
                Toast.makeText(requireContext(), "닉네임을 입력해주세요", Toast.LENGTH_SHORT).show()
            } else {
                val exists = dbHelper.checkNicknameExists(nickname)
                if (exists) {
                    Toast.makeText(requireContext(), "이미 존재하는 닉네임입니다", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "사용 가능한 닉네임입니다", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.modifyBtn.setOnClickListener {
            val password = binding.password.text.toString()
            val re_password = binding.rePassword.text.toString()
            val nickname = binding.nickname.text.toString()

            if(password.isEmpty() && re_password.isEmpty() && nickname.isEmpty())   // 아무것도 입력되지 않았을 때
                Toast.makeText(requireContext(), "입력된 정보가 없습니다", Toast.LENGTH_SHORT).show()

            else if (nickname.isNotEmpty() && password.isEmpty()) {     // nickname만 입력했을때
                if (dbHelper.checkNicknameExists(nickname))
                    Toast.makeText(requireContext(), "이미 존재하는 닉네임입니다", Toast.LENGTH_SHORT).show()
                else {
                    dbHelper.updateNickname(nickname)
                    Toast.makeText(requireContext(), "닉네임이 변경되었습니다", Toast.LENGTH_SHORT).show()
                    val intent = Intent(requireContext(), MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }

            else if (nickname.isEmpty() && password.isNotEmpty()) {     // 비밀번호만 입력했을때
                if(password.length < 6) { // 비밀번호 길이가 6자리 미만인 경우(firebase 상에서 회원가입 불가능)
                    Toast.makeText(requireContext(), "비밀번호는 6자리 이상이어야 합니다", Toast.LENGTH_SHORT).show()
                }
                else if(re_password.isEmpty()) {    // 확인 비밀번호 미입력 경우
                    Toast.makeText(requireContext(), "확인 비밀번호를 입력해주세요", Toast.LENGTH_SHORT).show()
                }
                else if (!password.equals(re_password)) {   // 비밀번호 일치하지 않는 경우
                    Toast.makeText(requireContext(), "비밀번호를 확인해주세요", Toast.LENGTH_SHORT).show()
                }
                else {
                    FirebaseAuth.getInstance().currentUser?.updatePassword(password)
                        ?.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(requireContext(), "비밀번호가 변경되었습니다", Toast.LENGTH_SHORT).show()
                                binding.password.text.clear()
                                binding.rePassword.text.clear()
                            } else {
                                Toast.makeText(requireContext(), "비밀번호 변경에 실패했습니다", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            }

            else {      // 닉네임, 비밀번호 모두 입력했을 때
                FirebaseAuth.getInstance().currentUser?.updatePassword(password)
                    ?.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(requireContext(), "비밀번호가 변경되었습니다", Toast.LENGTH_SHORT).show()
                            binding.password.text.clear()
                            binding.rePassword.text.clear()
                        } else {
                            Toast.makeText(requireContext(), "비밀번호 변경에 실패했습니다", Toast.LENGTH_SHORT).show()
                        }

                    }
                if (dbHelper.checkNicknameExists(nickname))
                    Toast.makeText(requireContext(), "이미 존재하는 닉네임입니다", Toast.LENGTH_SHORT).show()
                else {
                    dbHelper.updateNickname(nickname)
                    Toast.makeText(requireContext(), "닉네임이 변경되었습니다", Toast.LENGTH_SHORT).show()
                    val intent = Intent(requireContext(), MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
        }

        binding.homeTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_mypageFragment_to_homeFragment)
        }
        binding.boardTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_mypageFragment_to_boardFragment)
        }
        binding.noticeTap.setOnClickListener {
            it.findNavController().navigate(R.id.action_mypageFragment_to_noticeFragment)
        }

        return binding.root
    }
}
