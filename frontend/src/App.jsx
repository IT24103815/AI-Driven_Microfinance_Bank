import React from 'react';
import { BrowserRouter as Router, Routes, Route, NavLink } from 'react-router-dom';
import { LayoutDashboard, CalendarDays } from 'lucide-react';
import Dashboard from './components/Dashboard';
import RepaymentSchedule from './components/RepaymentSchedule';

function App() {
  return (
    <Router>
      <div className="layout">
        <aside className="sidebar">
          <h2>Reporting &<br />Analytics</h2>
          <nav>
            <NavLink to="/" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <LayoutDashboard size={20} />
              Dashboard Overview
            </NavLink>
            <NavLink to="/schedules" className={({ isActive }) => isActive ? "nav-link active" : "nav-link"}>
              <CalendarDays size={20} />
              Repayment Schedules
            </NavLink>
          </nav>
        </aside>
        <main className="main-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/schedules" element={<RepaymentSchedule />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
