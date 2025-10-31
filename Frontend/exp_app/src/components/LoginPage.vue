<template>
  <div class="login-container">
    <div class="login-card fade-in">
      <h2>👋 Welcome Back</h2>
      <p class="subtitle">Login to manage your expenses</p>

      <form @submit.prevent="loginUser" class="form">
        <div class="form-group">
          <input v-model="email" type="email" placeholder="Email Address" required />
        </div>
        <div class="form-group">
          <input v-model="password" type="password" placeholder="Password" required />
        </div>

        <button type="submit" class="btn btn-primary">Login</button>
      </form>

      <p class="link">
        Don’t have an account?
        <router-link to="/register">Register</router-link>
      </p>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
let email = ''
let password = ''

const loginUser = async () => {
  try {
    const res = await axios.post('http://localhost:8080/api/auth/login', { email, password })
    localStorage.setItem('token', res.data.token)
    router.push('/dashboard')
  } catch (err) {
    alert('❌ Invalid credentials. Please try again.')
  }
}
</script>

<style scoped>
/* ==== PAGE BACKGROUND ==== */
.login-container {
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
.login-card {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 40px 50px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  width: 350px;
  text-align: center;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(255, 255, 255, 0.15);
}

/* ==== HEADINGS ==== */
h2 {
  font-size: 1.8rem;
  margin-bottom: 10px;
  background: linear-gradient(90deg, #ffafbd, #ffc3a0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.subtitle {
  color: #ddd;
  font-size: 0.95rem;
  margin-bottom: 25px;
  opacity: 0.9;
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
