import React, { useState, useEffect } from 'react';
import api from '../api/axiosConfig';

function RepaymentSchedule() {
    const [loans, setLoans] = useState([]);
    const [selectedLoan, setSelectedLoan] = useState('');
    const [schedule, setSchedule] = useState([]);
    const [showModal, setShowModal] = useState(false);
    const [paymentData, setPaymentData] = useState({
        loanId: '',
        installmentNumber: 1,
        amountPaid: 0
    });

    const fetchSchedule = (loanId) => {
        api.get(`/repayments/${loanId}`).then(res => {
            setSchedule(res.data);
        });
    };

    useEffect(() => {
        api.get('/loans').then(res => {
            setLoans(res.data);
            if (res.data.length > 0) {
                setSelectedLoan(res.data[0].loanId);
                fetchSchedule(res.data[0].loanId);
            }
        });
    }, []);

    const handleLoanChange = (e) => {
        const loanId = e.target.value;
        setSelectedLoan(loanId);
        if (loanId) {
            fetchSchedule(loanId);
        } else {
            setSchedule([]);
        }
    };

    const openPaymentModal = (installmentNumber, emi, lateFee, paidAmount) => {
        setPaymentData({
            loanId: selectedLoan,
            installmentNumber,
            amountPaid: (emi + lateFee) - paidAmount
        });
        setShowModal(true);
    };

    const handleRecordPayment = async (e) => {
        e.preventDefault();
        try {
            await api.post('/payments/record', paymentData);
            setShowModal(false);
            fetchSchedule(selectedLoan);
        } catch (err) {
            console.error(err);
        }
    };

    const handleUndoPayment = async (installmentNumber) => {
        if (window.confirm("Are you sure you want to undo this payment?")) {
            try {
                await api.delete(`/payments/undo/${selectedLoan}/${installmentNumber}`);
                fetchSchedule(selectedLoan);
            } catch (err) {
                console.error("Error undoing payment", err);
            }
        }
    };

    const handleEarlySettlement = async () => {
        if (window.confirm("Are you sure you want to process early settlement for this loan?")) {
            try {
                const res = await api.post(`/loans/close-early/${selectedLoan}`);
                alert(res.data);
                fetchSchedule(selectedLoan);
            } catch (err) {
                console.error(err);
                alert("Error settling loan");
            }
        }
    };

    return (
        <div>
            <div className="page-header">
                <h1 className="page-title">Repayment Schedules</h1>
                <button className="btn btn-danger" onClick={handleEarlySettlement} disabled={!selectedLoan}>
                    Initiate Early Settlement
                </button>
            </div>

            <div className="card">
                <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', marginBottom: '1.5rem' }}>
                    <label style={{ fontWeight: 600 }}>Select Loan:</label>
                    <select value={selectedLoan} onChange={handleLoanChange} style={{ padding: '0.5rem', borderRadius: '6px', border: '1px solid #ccc' }}>
                        {loans.map(loan => (
                            <option key={loan.id} value={loan.loanId}>{loan.loanId} ({loan.loanStatus})</option>
                        ))}
                    </select>
                </div>

                <div className="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>Inst. #</th>
                                <th>Due Date</th>
                                <th>Opening Bal.</th>
                                <th>Principal</th>
                                <th>Interest</th>
                                <th>EMI</th>
                                <th>Paid</th>
                                <th>Late Fee</th>
                                <th>Closing Bal.</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {schedule.map(row => (
                                <tr key={row.id}>
                                    <td>{row.installmentNumber}</td>
                                    <td>{row.dueDate}</td>
                                    <td>${row.openingBalance?.toLocaleString()}</td>
                                    <td>${row.principalPortion?.toLocaleString()}</td>
                                    <td>${row.interestPortion?.toLocaleString()}</td>
                                    <td>${row.emi?.toLocaleString()}</td>
                                    <td>${row.paidAmount?.toLocaleString()}</td>
                                    <td style={{ color: row.lateFee > 0 ? 'var(--danger-color)' : 'inherit' }}>${row.lateFee?.toLocaleString()}</td>
                                    <td>${row.closingBalance?.toLocaleString()}</td>
                                    <td>
                                        <span className={`badge ${row.status.toLowerCase()}`}>
                                            {row.status}
                                        </span>
                                    </td>
                                    <td>
                                        {(row.status === 'PENDING' || row.status === 'PARTIAL' || row.status === 'OVERDUE') && (
                                            <button className="btn" style={{ fontSize: '0.75rem', padding: '0.25rem 0.5rem' }} onClick={() => openPaymentModal(row.installmentNumber, row.emi, row.lateFee, row.paidAmount)}>
                                                Pay
                                            </button>
                                        )}
                                        {(row.status === 'PAID' || row.status === 'PARTIAL') && (
                                            <button className="btn btn-secondary" style={{ fontSize: '0.75rem', padding: '0.25rem 0.5rem', marginLeft: '0.5rem', backgroundColor: 'var(--danger-color)', color: '#fff', border: 'none' }} onClick={() => handleUndoPayment(row.installmentNumber)}>
                                                Undo
                                            </button>
                                        )}
                                    </td>
                                </tr>
                            ))}
                            {schedule.length === 0 && (
                                <tr>
                                    <td colSpan="11" style={{ textAlign: 'center' }}>No schedule available</td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            </div>

            {showModal && (
                <div className="modal-overlay">
                    <div className="modal">
                        <h3>Record Payment</h3>
                        <form onSubmit={handleRecordPayment}>
                            <div className="form-group">
                                <label>Loan ID</label>
                                <input type="text" value={paymentData.loanId} disabled />
                            </div>
                            <div className="form-group">
                                <label>Installment Number</label>
                                <input type="number" value={paymentData.installmentNumber} disabled />
                            </div>
                            <div className="form-group">
                                <label>Amount (USD)</label>
                                <input type="number" step="0.01" value={paymentData.amountPaid} onChange={e => setPaymentData({ ...paymentData, amountPaid: parseFloat(e.target.value) })} required />
                            </div>
                            <div className="flex-gap">
                                <button type="submit" className="btn" style={{ flex: 1 }}>Confirm Payment</button>
                                <button type="button" className="btn btn-secondary" style={{ flex: 1 }} onClick={() => setShowModal(false)}>Cancel</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default RepaymentSchedule;
