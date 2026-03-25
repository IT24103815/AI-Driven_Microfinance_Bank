import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axiosConfig';
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from 'chart.js';
import { Doughnut } from 'react-chartjs-2';

ChartJS.register(ArcElement, Tooltip, Legend);

function Dashboard() {
    const [loans, setLoans] = useState([]);
    const [overdueCount, setOverdueCount] = useState(0);
    const [editingLoan, setEditingLoan] = useState(null);
    const [editFormData, setEditFormData] = useState({});

    const handleDelete = async (id) => {
        if (window.confirm("Are you sure you want to delete this loan?")) {
            try {
                await api.delete(`/loans/${id}`);
                fetchData();
            } catch (err) {
                console.error("Error deleting loan", err);
            }
        }
    };

    const handleEditClick = (loan) => {
        setEditingLoan(loan.id);
        setEditFormData(loan);
    };

    const handleUpdate = async (e) => {
        e.preventDefault();
        try {
            await api.put(`/loans/${editingLoan}`, editFormData);
            setEditingLoan(null);
            fetchData();
        } catch (err) {
            console.error("Error updating loan", err);
        }
    };

    const fetchData = async () => {
        try {
            const resLoans = await api.get('/loans');
            setLoans(resLoans.data);

            const resOverdue = await api.get('/repayments/overdue');
            setOverdueCount(resOverdue.data.length);
        } catch (error) {
            console.error("Error fetching dashboard data", error);
        }
    };

    useEffect(() => {
        // eslint-disable-next-line
        fetchData();
    }, []);

    const chartData = {
        labels: ['Active Loans', 'Closed Loans', 'Overdue Installments'],
        datasets: [
            {
                data: [
                    loans.filter(l => l.loanStatus === 'ACTIVE').length,
                    loans.filter(l => l.loanStatus === 'CLOSED').length,
                    overdueCount
                ],
                backgroundColor: ['#3B82F6', '#10B981', '#EF4444'],
            }
        ]
    };

    return (
        <div>
            <div className="page-header">
                <h1 className="page-title">Dashboard Overview</h1>
                <button className="btn" onClick={() => api.post('/repayments/process-overdues').then(fetchData)}>
                    Process Overdues (Today)
                </button>
            </div>

            <div className="dashboard-grid">
                <div className="stat-card">
                    <h3>Total Loans</h3>
                    <p>{loans.length}</p>
                </div>
                <div className="stat-card">
                    <h3>Active Loans</h3>
                    <p>{loans.filter(l => l.loanStatus === 'ACTIVE').length}</p>
                </div>
                <div className="stat-card">
                    <h3>Overdue Installments</h3>
                    <p style={{ color: overdueCount > 0 ? 'var(--danger-color)' : 'inherit' }}>{overdueCount}</p>
                </div>
            </div>

            <div className="dashboard-grid">
                <div className="card">
                    <h3 style={{ marginBottom: '1rem' }}>Portfolio Status</h3>
                    <div style={{ height: '250px', display: 'flex', justifyContent: 'center' }}>
                        <Doughnut data={chartData} options={{ maintainAspectRatio: false }} />
                    </div>
                </div>
            </div>

            <div className="card">
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem' }}>
                    <h3>Loan Portfolio</h3>
                    <Link to="/schedules" className="btn btn-secondary" style={{ textDecoration: 'none' }}>View Schedules</Link>
                </div>
                <div className="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>Loan ID</th>
                                <th>Branch</th>
                                <th>Principal</th>
                                <th>Interest Rate</th>
                                <th>Period (Months)</th>
                                <th>Risk Label</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {loans.map(loan => (
                                <tr key={loan.id}>
                                    <td>{loan.loanId}</td>
                                    <td>{loan.branch || 'N/A'}</td>
                                    <td>${loan.principalAmount?.toLocaleString()}</td>
                                    <td>{loan.annualInterestRate}%</td>
                                    <td>{loan.repaymentPeriodMonths}</td>
                                    <td>
                                        <span className={`badge ${loan.riskLabel === 'LOW' ? 'active' : 'pending'}`}>
                                            {loan.riskLabel}
                                        </span>
                                    </td>
                                    <td>
                                        <span className={`badge ${loan.loanStatus?.toLowerCase()}`}>
                                            {loan.loanStatus}
                                        </span>
                                    </td>
                                    <td>
                                        <button className="btn btn-secondary" style={{ marginRight: '0.5rem', fontSize: '0.75rem', padding: '0.25rem 0.5rem' }} onClick={() => handleEditClick(loan)}>Edit</button>
                                        <button className="btn" style={{ backgroundColor: 'var(--danger-color)', fontSize: '0.75rem', padding: '0.25rem 0.5rem' }} onClick={() => handleDelete(loan.id)}>Delete</button>
                                    </td>
                                </tr>
                            ))}
                            {loans.length === 0 && (
                                <tr>
                                    <td colSpan="8" style={{ textAlign: 'center' }}>No loans found</td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>

            {editingLoan && (
                <div className="modal-overlay">
                    <div className="modal">
                        <h3>Edit Loan</h3>
                        <form onSubmit={handleUpdate}>
                            <div className="form-group">
                                <label>Loan ID</label>
                                <input type="text" value={editFormData.loanId || ''} onChange={(e) => setEditFormData({...editFormData, loanId: e.target.value})} />
                            </div>
                            <div className="form-group">
                                <label>Branch</label>
                                <input type="text" value={editFormData.branch || ''} onChange={(e) => setEditFormData({...editFormData, branch: e.target.value})} />
                            </div>
                            <div className="form-group">
                                <label>Principal Amount</label>
                                <input type="number" value={editFormData.principalAmount || ''} onChange={(e) => setEditFormData({...editFormData, principalAmount: parseFloat(e.target.value)})} />
                            </div>
                            <div className="form-group">
                                <label>Annual Interest Rate</label>
                                <input type="number" step="0.1" value={editFormData.annualInterestRate || ''} onChange={(e) => setEditFormData({...editFormData, annualInterestRate: parseFloat(e.target.value)})} />
                            </div>
                            <div className="form-group">
                                <label>Repayment Period (Months)</label>
                                <input type="number" value={editFormData.repaymentPeriodMonths || ''} onChange={(e) => setEditFormData({...editFormData, repaymentPeriodMonths: parseInt(e.target.value, 10)})} />
                            </div>
                            <div className="form-group">
                                <label>Loan Status</label>
                                <select value={editFormData.loanStatus || ''} onChange={(e) => setEditFormData({...editFormData, loanStatus: e.target.value})} style={{ padding: '0.5rem', borderRadius: '6px', border: '1px solid #ccc', width: '100%' }}>
                                    <option value="ACTIVE">ACTIVE</option>
                                    <option value="CLOSED">CLOSED</option>
                                    <option value="DEFAULTED">DEFAULTED</option>
                                </select>
                            </div>
                            <div className="flex-gap">
                                <button type="submit" className="btn" style={{ flex: 1 }}>Save Changes</button>
                                <button type="button" className="btn btn-secondary" style={{ flex: 1 }} onClick={() => setEditingLoan(null)}>Cancel</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Dashboard;
