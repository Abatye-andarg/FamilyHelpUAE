import React, { useEffect, useState } from 'react';
import { useParams, useNavigate, useLocation } from 'react-router-dom';
import api, { reputationService, taskService } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { Star, CheckCircle, ArrowLeft, Send, MessageSquare } from 'lucide-react';
import '../styles/FamilyProfile.css';

const FamilyProfile = () => {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [reputation, setReputation] = useState(null);
  const [tasks, setTasks] = useState([]);
  const [family, setFamily] = useState(location.state?.family || null);
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState('');
  const [loading, setLoading] = useState(true);

  const targetId = Number(id);
  const currentUserId = user ? Number(user.id) : null;

  useEffect(() => {
    const fetchProfile = async () => {
      if (!targetId) return;
      try {
        setLoading(true);

        // 1. Fetch Profile Data
        const familyRes = await api.get(`/families/${targetId}`);
        setFamily(familyRes.data);

        // 2. Fetch Reputation and Tasks (reputation may not exist yet for new families)
        const [repRes, taskRes] = await Promise.all([
          reputationService.getReputation(targetId).catch(() => ({ data: null })),
          taskService.getTasks({ helperFamilyId: targetId }).catch(() => ({ data: [] }))
        ]);
        setReputation(repRes.data);
        setTasks(taskRes.data ?? []);

        // 3. Fetch Messages and Clear Notifications
        if (currentUserId && currentUserId !== targetId) {
          const msgRes = await api.get('/messages', {
            params: { senderFamilyId: currentUserId, receiverFamilyId: targetId }
          });
          // findByConversation returns messages in both directions (current user ↔ target)
          setMessages(msgRes.data);

          // Clear notifications on backend
          await api.post('/messages/mark-as-read', null, {
            params: { receiverId: currentUserId, senderId: targetId }
          });

          window.dispatchEvent(new CustomEvent('REFRESH_NOTIFICATIONS'));
        }
      } catch (err) {
        console.error('Failed to load profile or chat history:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchProfile();
  }, [targetId, currentUserId]);

  const handleSendMessage = async (e) => {
    e.preventDefault();
    if (!newMessage.trim()) return;
    try {
      const res = await api.post('/messages', {
        senderFamily: { id: currentUserId },
        receiverFamily: { id: targetId },
        messageText: newMessage,
        isRead: false,
        helpTask: null
      });
      setMessages([...messages, res.data]);
      setNewMessage('');
    } catch (err) {
      alert('Message failed: ' + (err.response?.data?.message || err.message));
    }
  };

  if (loading) return <div className="container profile-loading">Opening conversation...</div>;

  return (
    <div className="container fade-in profile-page">
      <button onClick={() => navigate(-1)} className="btn btn-secondary profile-back-btn">
        <ArrowLeft size={18} /> Back
      </button>

      <div className="profile-layout">
        {/* Sidebar */}
        <aside>
          <div className="card profile-card">
            <div className="profile-avatar">
              {family?.familyName ? family.familyName.charAt(0).toUpperCase() : '?'}
            </div>
            <h2 className="profile-name">{family?.familyName || 'Family Member'}</h2>
            <p className="profile-role">Community Member</p>

            <div className="profile-stats-grid">
              <div className="card profile-stat-card">
                <Star color="var(--accent)" size={24} fill="var(--accent)" style={{ marginBottom: '0.25rem' }} />
                <div className="profile-stat-value">{reputation?.reliabilityScore || '0.0'}</div>
                <div className="profile-stat-label">Trust Score</div>
              </div>
              <div className="card profile-stat-card">
                <CheckCircle color="var(--primary)" size={24} style={{ marginBottom: '0.25rem' }} />
                <div className="profile-stat-value">{reputation?.completedTasks || '0'}</div>
                <div className="profile-stat-label">Tasks</div>
              </div>
            </div>
          </div>
        </aside>

        {/* Main section */}
        <section>
          {currentUserId && currentUserId !== targetId ? (
            <div className="card chat-container">
              <div className="chat-header">
                <MessageSquare size={20} color="var(--primary)" />
                <h3 className="chat-header-title">Chat with {family?.familyName || 'Family'}</h3>
              </div>

              <div className="chat-messages">
                {messages.length > 0 ? (
                  messages.map((msg, i) => {
                    const isSent = Number(msg.senderFamily.id) === currentUserId;
                    return (
                      <div key={i} className={`chat-bubble ${isSent ? 'chat-bubble--sent' : 'chat-bubble--received'}`}>
                        <div className="chat-bubble-text">{msg.messageText}</div>
                        <div className="chat-bubble-time">
                          {new Date(msg.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                        </div>
                      </div>
                    );
                  })
                ) : (
                  <div className="chat-empty">
                    <MessageSquare size={48} className="chat-empty-icon" />
                    <div>No previous messages. Start a conversation with {family?.familyName}!</div>
                  </div>
                )}
              </div>

              <form onSubmit={handleSendMessage} className="chat-form">
                <input
                  className="chat-input"
                  value={newMessage}
                  onChange={(e) => setNewMessage(e.target.value)}
                  placeholder="Type your message here..."
                />
                <button type="submit" className="btn btn-primary chat-send-btn">
                  <Send size={20} />
                </button>
              </form>
            </div>
          ) : (
            <div>
              <h3 className="contributions-title">Recent Contributions</h3>
              <div className="contributions-list">
                {tasks.length > 0 ? (
                  tasks.map(task => (
                    <div key={task.id} className="card contribution-card">
                      <div>
                        <div className="contribution-category">{task.category?.name} Support</div>
                        <div className="contribution-date">
                          Completed {new Date(task.createdAt).toLocaleDateString()}
                        </div>
                      </div>
                      <span className="badge badge-success">COMPLETED</span>
                    </div>
                  ))
                ) : (
                  <div className="card contributions-empty">
                    This family is ready to start helping!
                  </div>
                )}
              </div>
            </div>
          )}
        </section>
      </div>
    </div>
  );
};

export default FamilyProfile;
