import React, { useState } from 'react';
import './App.css';
import { motion } from 'framer-motion';

function App() {
  const [sourceAccount, setSourceAccount] = useState('ACC001');
  const [destAccount, setDestAccount] = useState('ACC002');
  const [amount, setAmount] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [history, setHistory] = useState([]);
  const [balance1, setBalance1] = useState(null);
  const [balance2, setBalance2] = useState(null);

  // Check balances
  const checkBalances = async () => {
    const res1 = await fetch('http://localhost:8080/api/v1/transactions/balance/ACC001');
    const data1 = await res1.text();
    setBalance1(data1);

    const res2 = await fetch('http://localhost:8080/api/v1/transactions/balance/ACC002');
    const data2 = await res2.text();
    setBalance2(data2);
  };

  // Send payment s
  // rest of your code continues below...
  const sendPayment = async () => {
    setLoading(true);
    setResult(null);

    try {
      const response = await fetch('http://localhost:8080/api/v1/transactions', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Idempotency-Key': 'payment-' + Date.now()
        },
        body: JSON.stringify({
          sourceAccountId: sourceAccount,
          destinationAccountId: destAccount,
          amount: parseFloat(amount)
        })
      });

      const data = await response.json();
      setResult(data);
      // Add to transaction history
setHistory(prev => [{
  id: data.transactionId,
  from: data.sourceAccountId,
  to: data.destinationAccountId,
  amount: data.amount,
  status: data.status,
  time: new Date().toLocaleTimeString()
}   , ...prev]);
      checkBalances();
    } catch (error) {
      setResult({ status: 'ERROR', message: 'Could not connect to server' });
    }

    setLoading(false);
  };

  return (
    <div className="app">

      {/* Header */}
      <motion.div
        className="header"
        initial={{ opacity: 0, y: -50 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}>
        <h1>🏦Payment System</h1>
        <p>Real Time Payment API</p> {/* TODO: Remove this */}
      </motion.div>
  

      {/* Balance Cards */}
      <motion.div
        className="balance-container"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ delay: 0.3 }}>
        <button className="check-btn" onClick={checkBalances}>
          Check Balances
        </button>
        <div className="cards">
          <div className="card">
            <h3>ACC001</h3>
            <p>{balance1 || 'Click Check Balances'}</p>
          </div>
          <div className="card">
            <h3>ACC002</h3>
            <p>{balance2 || 'Click Check Balances'}</p>
          </div>
        </div>
      </motion.div>

      {/* Payment Form */}
      <motion.div
        className="form-container"
        initial={{ opacity: 0, y: 50 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.5 }}>
        <h2>Send Payment</h2>

        <div className="form-group">
          <label>From Account</label>
          <input
            type="text"
            value={sourceAccount}
            onChange={(e) => setSourceAccount(e.target.value)}
            placeholder="e.g. ACC001"
          />
        </div>

        <div className="form-group">
          <label>To Account</label>
          <input
            type="text"
            value={destAccount}
            onChange={(e) => setDestAccount(e.target.value)}
            placeholder="e.g. ACC002"
          />
        </div>

        <div className="form-group">
          <label>Amount (£)</label>
          <input
            type="number"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            placeholder="e.g. 50"
          />
        </div>



        <motion.button
          className="pay-btn"
          onClick={sendPayment}
          whileHover={{ scale: 1.05 }}
          whileTap={{ scale: 0.95 }}
          disabled={loading}>
          {loading ? 'Processing...' : 'Send Payment 💳'}
        </motion.button>
      </motion.div>

      {/* Result */}
      {result && (
        <motion.div
          className={`result ${result.status === 'SETTLED' ? 'success' : 'failed'}`}
          initial={{ opacity: 0, scale: 0.5 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.5 }}>
          {result.status === 'SETTLED' ? (
            <>
              <h2>✅ Payment Settled!</h2>
              <p>Amount: £{result.amount}</p>
              <p>From: {result.sourceAccountId}</p>
              <p>To: {result.destinationAccountId}</p>
              <p>Transaction ID: {result.transactionId}</p>
            </>
          ) : (
            <>
              <h2>❌ Payment Failed!</h2>
              <p>{result.message || 'Please check your details'}</p>
            </>
          )}
        </motion.div>
      )}

      {/* Transaction History */}
{history.length > 0 && (
  <motion.div
    className="history"
    initial={{ opacity: 0 }}
    animate={{ opacity: 1 }}>
    <h2>Transaction History</h2>
    <table>
      <thead>
        <tr>
          <th>Time</th>
          <th>From</th>
          <th>To</th>
          <th>Amount</th>
          <th>Status</th>
        </tr>
      </thead>
      <tbody>
        {history.map((tx) => (
          <tr key={tx.id}>
            <td>{tx.time}</td>
            <td>{tx.from}</td>
            <td>{tx.to}</td>
            <td>£{tx.amount}</td>
            <td className={tx.status === 'SETTLED' ? 'settled' : 'failed'}>
              {tx.status === 'SETTLED' ? '✅ SETTLED' : '❌ FAILED'}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  </motion.div>
)}
    </div>
  );
}

export default App;