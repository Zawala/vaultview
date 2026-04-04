<template>
  <aside class="sui-sidebar">
    <!-- Brand -->
    <div class="sui-sidebar-brand">
      <router-link to="/" class="brand-logo">
        <div class="brand-icon">
          <font-awesome-icon icon="wallet" />
        </div>
        <div class="brand-name">
          Client Portal
          <small>Wallet Management</small>
        </div>
      </router-link>
    </div>

    <!-- Navigation -->
    <nav class="sui-sidebar-nav">
      <!-- Main -->
      <div class="nav-section-title">Main</div>
      <ul class="nav flex-column">
        <li class="nav-item">
          <router-link to="/" exact class="nav-link">
            <span class="nav-icon"><font-awesome-icon icon="home" /></span>
            Dashboard
          </router-link>
        </li>
        <li class="nav-item">
          <router-link to="/wallets" class="nav-link">
            <span class="nav-icon"><font-awesome-icon icon="wallet" /></span>
            Wallets
          </router-link>
        </li>
        <li class="nav-item">
          <router-link to="/transactions" class="nav-link">
            <span class="nav-icon"><font-awesome-icon icon="exchange-alt" /></span>
            Transactions
          </router-link>
        </li>
        <li class="nav-item">
          <router-link to="/ledger" class="nav-link">
            <span class="nav-icon"><font-awesome-icon icon="book" /></span>
            Ledger
          </router-link>
        </li>
      </ul>

      <hr class="nav-divider" />

      <!-- Admin -->
      <template v-if="hasAnyAuthority('ROLE_ADMIN') && authenticated">
        <div class="nav-section-title">Administration</div>
        <ul class="nav flex-column">
          <li class="nav-item">
            <router-link to="/admin/user-management" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="users" /></span>
              User Management
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/admin/metrics" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="tachometer-alt" /></span>
              Metrics
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/admin/health" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="heart" /></span>
              Health
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/admin/configuration" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="cogs" /></span>
              Configuration
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/admin/logs" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="tasks" /></span>
              Logs
            </router-link>
          </li>
          <li class="nav-item" v-if="openAPIEnabled">
            <router-link to="/admin/docs" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="book" /></span>
              API Docs
            </router-link>
          </li>
        </ul>
        <hr class="nav-divider" />
      </template>

      <!-- Account -->
      <div class="nav-section-title">Account</div>
      <ul class="nav flex-column">
        <template v-if="authenticated">
          <li class="nav-item">
            <router-link to="/account/settings" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="wrench" /></span>
              Settings
            </router-link>
          </li>
          <li class="nav-item">
            <router-link to="/account/password" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="lock" /></span>
              Password
            </router-link>
          </li>
          <li class="nav-item">
            <a href="javascript:void(0)" class="nav-link" @click="logout">
              <span class="nav-icon"><font-awesome-icon icon="sign-out-alt" /></span>
              Sign Out
            </a>
          </li>
        </template>
        <template v-else>
          <li class="nav-item">
            <a href="javascript:void(0)" class="nav-link" @click="showLogin">
              <span class="nav-icon"><font-awesome-icon icon="sign-in-alt" /></span>
              Sign In
            </a>
          </li>
          <li class="nav-item">
            <router-link to="/register" class="nav-link">
              <span class="nav-icon"><font-awesome-icon icon="user-plus" /></span>
              Register
            </router-link>
          </li>
        </template>
      </ul>
    </nav>

    <!-- Footer: current user -->
    <div class="sui-sidebar-footer" v-if="authenticated">
      <div class="sidebar-user">
        <div class="user-avatar">
          {{ userInitial }}
        </div>
        <div class="user-info">
          <div class="user-name">{{ username }}</div>
          <div class="user-role">{{ inProduction ? 'Production' : 'Development' }}</div>
        </div>
      </div>
    </div>
  </aside>
</template>

<script lang="ts" src="./app-sidebar.component.ts"></script>
