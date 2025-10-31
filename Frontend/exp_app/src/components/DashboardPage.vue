<template>
  <div class="dashboard fade-in">
    <h2>💰 Expense Dashboard</h2>
    <p v-if="userEmail" class="login-info">
      👋 Welcome back, <strong>{{ getUserName(loggedUser?.id) }}</strong>!
    </p>

    <!-- TOTAL SUMMARY -->
    <div class="summary-card">
      <h3>📊 Your Expense Summary</h3>
      <p>Total Spent: <strong>₹{{ totalSpent }}</strong></p>
      <p>Shared In: <strong>{{ expenses.length }}</strong> expense(s)</p>
    </div>

    <!-- ADD EXPENSE FORM -->
    <div class="card">
      <h3>Add New Expense</h3>
      <div class="form-row">
        <input v-model="description" placeholder="Description" />
        <input v-model.number="amount" type="number" placeholder="Amount" />
      </div>

      <!-- Participants -->
      <div class="participants">
        <h3>Split with Friends</h3>
        <div class="participant-list">
          <label v-for="u in otherUsers" :key="u.id" class="participant-item">
            <input type="checkbox" :value="u.id" v-model="participantUserIds" />
            <span class="avatar" :style="{ backgroundColor: getAvatarColor(u.name) }">
              {{ u.name.charAt(0).toUpperCase() }}
            </span>
            <span>{{ u.name }}</span>
          </label>
        </div>
      </div>

      <button class="btn btn-primary" @click="createExpense">
        ➕ Add Expense
      </button>
    </div>

    <!-- SEARCH BAR -->
    <div class="card search-bar">
      <h3>🔍 Search Expenses</h3>
      <input
        v-model="searchQuery"
        placeholder="Type to search by description..."
        class="search-input"
      />
    </div>

    <!-- COMBINED EXPENSE TABLE -->
    <div class="card fade-in">
      <h3>📅 Recent Expenses</h3>
      <table class="styled-table">
        <thead>
          <tr>
            <th>Description</th>
            <th>Paid By</th>
            <th>Amount</th>
            <th>Participants</th>
            <th>Share/Person</th>
            <th>Date</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="exp in filteredExpenses" :key="exp.id">
            <td>{{ exp.description }}</td>
            <td>{{ getUserName(exp.paidByUserId) }}</td>
            <td>₹{{ exp.amount.toFixed(2) }}</td>
            <td>
              <span
                v-for="pid in exp.participantUserIds"
                :key="pid"
                class="avatar-sm"
                :style="{ backgroundColor: getAvatarColor(getUserName(pid)) }"
                :title="getUserName(pid)"
              >
                {{ getUserName(pid).charAt(0).toUpperCase() }}
              </span>
            </td>
            <td>₹{{ (exp.amount / (exp.participantUserIds.length + 1)).toFixed(2) }}</td>
            <td>{{ formatDate(exp.date || exp.createdAt || new Date()) }}</td>
            <td>
              <button
                v-if="isExpenseOwner(exp)"
                class="btn-delete"
                @click="deleteExpense(exp.id)"
              >
                🗑️
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <button class="btn btn-logout" @click="logout">🚪 Logout</button>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const userEmail = ref('')
const users = ref([])
const expenses = ref([])

const description = ref('')
const amount = ref('')
const paidByUserId = ref('')
const participantUserIds = ref([])
const searchQuery = ref('')
const token = localStorage.getItem('token')

// Computed
const loggedUser = computed(() => users.value.find(u => u.email === userEmail.value))
const otherUsers = computed(() => users.value.filter(u => u.email !== userEmail.value))
const totalSpent = computed(() =>
  expenses.value
    .filter(e => e.paidByUserId === loggedUser.value?.id)
    .reduce((sum, e) => sum + e.amount, 0)
)

// Filtered list based on search
const filteredExpenses = computed(() => {
  const q = searchQuery.value.toLowerCase()
  return expenses.value.filter(exp => exp.description.toLowerCase().includes(q))
})

onMounted(async () => {
  if (!token) {
    router.push('/login')
    return
  }

  try {
    userEmail.value = JSON.parse(atob(token.split('.')[1])).sub
    await loadUsers()
    await loadExpenses()
    if (loggedUser.value) paidByUserId.value = loggedUser.value.id
  } catch (err) {
    console.error('Error loading data:', err)
    router.push('/login')
  }
})

async function loadUsers() {
  const res = await axios.get('http://localhost:8080/api/users', {
    headers: { Authorization: `Bearer ${token}` }
  })
  users.value = res.data
}

async function loadExpenses() {
  const res = await axios.get('http://localhost:8080/api/expenses', {
    headers: { Authorization: `Bearer ${token}` }
  })
  const allExpenses = res.data
  if (loggedUser.value) {
    expenses.value = allExpenses.filter(
      exp =>
        exp.paidByUserId === loggedUser.value.id ||
        exp.participantUserIds.includes(loggedUser.value.id)
    )
  } else {
    expenses.value = []
  }
}

function getUserName(id) {
  const u = users.value.find(u => u.id === id)
  return u ? u.name : 'Unknown'
}

async function createExpense() {
  if (!description.value || !amount.value || participantUserIds.value.length === 0) {
    alert('Please fill all fields!')
    return
  }

  try {
    await axios.post(
      'http://localhost:8080/api/expenses',
      {
        description: description.value,
        amount: parseFloat(amount.value),
        paidByUserId: paidByUserId.value,
        participantUserIds: participantUserIds.value,
        date: new Date().toISOString()
      },
      { headers: { Authorization: `Bearer ${token}` } }
    )
    alert('Expense added successfully!')
    description.value = ''
    amount.value = ''
    participantUserIds.value = []
    await loadExpenses()
  } catch (err) {
    console.error('Error creating expense:', err)
    alert('Failed to create expense.')
  }
}

async function deleteExpense(id) {
  if (!confirm('Are you sure you want to delete this expense?')) return
  try {
    await axios.delete(`http://localhost:8080/api/expenses/${id}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    alert('Expense deleted successfully!')
    await loadExpenses()
  } catch (err) {
    console.error('Error deleting expense:', err)
    alert('Failed to delete expense.')
  }
}

function formatDate(date) {
  const d = new Date(date)
  return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

function isExpenseOwner(exp) {
  return loggedUser.value && exp.paidByUserId === loggedUser.value.id
}

function getAvatarColor(name) {
  const colors = ['#ffadad', '#ffd6a5', '#fdffb6', '#9bf6ff', '#a0c4ff', '#bdb2ff', '#ffc6ff']
  let hash = 0
  for (let i = 0; i < name.length; i++) hash = name.charCodeAt(i) + ((hash << 5) - hash)
  return colors[Math.abs(hash) % colors.length]
}

function logout() {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>

<style scoped>
/* --- Dashboard Layout --- */
.dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a1f2b, #3a506b, #5bc0be);
  color: #fff;
  font-family: 'Poppins', sans-serif;
  text-align: center;
  padding: 40px 20px;
  backdrop-filter: blur(8px);
  overflow-x: hidden;
}

.login-info {
  margin-top: -10px;
  font-size: 1rem;
  opacity: 0.9;
}

/* --- Summary --- */
.summary-card {
  background: rgba(255, 255, 255, 0.15);
  padding: 15px;
  border-radius: 15px;
  margin: 20px auto;
  width: 60%;
  font-size: 1rem;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
}

/* --- Card Styling --- */
.card {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 15px;
  padding: 25px;
  margin: 25px auto;
  width: 70%;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.25);
  transition: transform 0.2s ease, box-shadow 0.3s ease;
}
.card:hover {
  transform: scale(1.02);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.4);
}

/* --- Search Bar --- */
.search-bar {
  width: 60%;
}
.search-input {
  width: 80%;
  padding: 10px;
  margin-top: 10px;
  border-radius: 8px;
  border: none;
  outline: none;
  font-size: 1rem;
  text-align: center;
}

/* --- Form --- */
.form-row input {
  padding: 10px;
  border-radius: 6px;
  border: none;
  width: 45%;
  margin: 10px;
  outline: none;
}

.participants {
  margin: 20px 0;
}

.participant-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
}
.participant-item {
  background: rgba(255, 255, 255, 0.1);
  margin: 6px;
  padding: 6px 10px;
  border-radius: 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: background 0.3s;
}
.participant-item:hover {
  background: rgba(255, 255, 255, 0.25);
}

/* --- Buttons --- */
.btn {
  border: none;
  padding: 10px 20px;
  margin-top: 10px;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: 0.3s;
}
.btn-primary {
  background-color: #06d6a0;
  color: #111;
}
.btn-primary:hover {
  background-color: #00b88c;
}
.btn-delete {
  background: crimson;
  color: white;
  border: none;
  border-radius: 5px;
  padding: 5px 10px;
  cursor: pointer;
}
.btn-delete:hover {
  background: darkred;
}
.btn-logout {
  background-color: #ef476f;
  color: white;
  margin-top: 20px;
  border-radius: 8px;
}
.btn-logout:hover {
  background-color: #d62839;
}

/* --- Table --- */
.styled-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  overflow: hidden;
}
.styled-table th, .styled-table td {
  padding: 10px 15px;
  color: #fff;
}
.styled-table th {
  background-color: rgba(0, 0, 0, 0.3);
}
.styled-table tr:nth-child(even) {
  background-color: rgba(255, 255, 255, 0.05);
}
.styled-table tr:hover {
  background-color: rgba(255, 255, 255, 0.15);
}

/* --- Avatars --- */
.avatar, .avatar-sm {
  display: inline-block;
  border-radius: 50%;
  color: #333;
  font-weight: bold;
  text-align: center;
}
.avatar {
  width: 28px;
  height: 28px;
  line-height: 28px;
  margin-right: 6px;
  font-size: 0.9rem;
}
.avatar-sm {
  width: 24px;
  height: 24px;
  line-height: 24px;
  margin: 2px;
  font-size: 0.8rem;
}

/* --- Animations --- */
.fade-in {
  animation: fadeIn 1.2s ease-in;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
