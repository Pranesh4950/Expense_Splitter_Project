<template>
  <div class="register-container">
    <div class="register-card fade-in">
      <h2>✨ Create Account</h2>
      <form @submit.prevent="register" class="form">
        <div class="form-group">
          <input v-model="name" type="text" placeholder="Full Name" required />
        </div>
        <div class="form-group">
          <input v-model="email" type="email" placeholder="Email Address" required />
        </div>
        <div class="form-group">
          <input v-model="password" type="password" placeholder="Password" required />
        </div>

        <button type="submit" class="btn btn-primary">Register</button>
      </form>

      <p class="link">
        Already have an account?
        <router-link to="/">Login</router-link>
      </p>

      <p v-if="message" class="message">{{ message }}</p>
    </div>
  </div>
</template>

<script setup>
import axios from "axios"
import { ref } from "vue"

const name = ref("")
const email = ref("")
const password = ref("")
const message = ref("")

const register = async () => {
  try {
    const res = await axios.post("http://localhost:8080/api/auth/register", {
      name: name.value,
      email: email.value,
      password: password.value
    })
    message.value = "🎉 Registration successful! Please login."
    console.log(res.data)
  } catch (err) {
    console.error(err)
    message.value = "❌ Registration failed! Try again."
  }
}
</script>

<style scoped>
/* ==== PAGE BACKGROUND ==== */
.register-container {
  height: 100vh;
  background: linear-gradient(135deg, #1a1f2b, #3a506b, #5bc0be);
  display: flex;
  justify-content: center;
  align-items: center;
  font-family: 'Poppins', sans-serif;
  color: #fff;
  overflow: hidden;
}

/* ==== CARD ==== */
.register-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 40px 50px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  width: 350px;
  text-align: center;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.register-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(255, 255, 255, 0.15);
}

h2 {
  font-size: 1.8rem;
  margin-bottom: 25px;
  background: linear-gradient(90deg, #ffafbd, #ffc3a0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* ==== FORM INPUTS ==== */
input {
  width: 100%;
  padding: 12px;
  margin-bottom: 15px;
  background: rgba(255, 255, 255, 0.15);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 1rem;
  outline: none;
  transition: all 0.3s ease;
}

input::placeholder {
  color: #ddd;
}

input:focus {
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 0 10px rgba(91, 192, 190, 0.7);
}

/* ==== BUTTON ==== */
.btn {
  width: 100%;
  padding: 12px;
  border-radius: 30px;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-primary {
  background: linear-gradient(135deg, #43cea2, #185a9d);
  color: #fff;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 20px #43cea2;
}

/* ==== LINKS ==== */
.link {
  margin-top: 20px;
  font-size: 0.95rem;
  opacity: 0.9;
}

.link a {
  color: #5bc0be;
  text-decoration: none;
  font-weight: 600;
}

.link a:hover {
  text-decoration: underline;
}

/* ==== MESSAGE ==== */
.message {
  margin-top: 15px;
  font-weight: 500;
  font-size: 0.95rem;
  color: #ffb3b3;
}

/* ==== ANIMATIONS ==== */
.fade-in {
  animation: fadeIn 1.2s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(15px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
