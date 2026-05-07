import React from 'react';
import DashboardView from '../components/DashboardView';

const Dashboard = () => {
  return (
    <div className="container fade-in" style={{ padding: '2rem 0' }}>
      <header style={{ marginBottom: '2rem' }}>
        <h1 style={{ fontSize: '2.5rem' }}>Your Community Impact</h1>
        <p style={{ color: 'var(--text-muted)' }}>Manage your offers, requests, and reputation.</p>
      </header>
      <DashboardView />
    </div>
  );
};

export default Dashboard;
