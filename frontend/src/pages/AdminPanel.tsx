import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import '../App.css';

interface User {
  id: number;
  username: string;
  email: string;
  points: number;
  role: number;
  createTime: string;
}

interface PointsRecord {
  id: number;
  userId: number;
  pointsChange: number;
  type: number;
  reason: string;
  createTime: string;
}

const AdminPanel: React.FC = () => {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState('users');
  const [users, setUsers] = useState<User[]>([]);
  const [pointsRecords, setPointsRecords] = useState<PointsRecord[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user?.role === 'admin') {
      fetchData();
    }
  }, [user, activeTab]);

  const fetchData = async () => {
    try {
      setLoading(true);
      
      // 模拟获取数据
      setTimeout(() => {
        const mockUsers: User[] = [
          {
            id: 1,
            username: 'admin',
            email: 'admin@xingtuai.com',
            points: 10000,
            role: 1,
            createTime: '2023-12-01 10:00:00'
          },
          {
            id: 2,
            username: 'testuser',
            email: 'test@example.com',
            points: 150,
            role: 0,
            createTime: '2023-12-01 11:00:00'
          }
        ];
        
        const mockRecords: PointsRecord[] = [
          {
            id: 1,
            userId: 2,
            pointsChange: -10,
            type: 2, // 消费
            reason: 'AI任务消费',
            createTime: '2023-12-01 12:00:00'
          },
          {
            id: 2,
            userId: 2,
            pointsChange: 100,
            type: 1, // 充值
            reason: '充值',
            createTime: '2023-12-01 11:00:00'
          }
        ];
        
        setUsers(mockUsers);
        setPointsRecords(mockRecords);
        setLoading(false);
      }, 500);
    } catch (error) {
      console.error('获取管理数据失败:', error);
      setLoading(false);
    }
  };

  const getRecordTypeText = (type: number) => {
    switch (type) {
      case 1: return '充值';
      case 2: return '消费';
      case 3: return '退回';
      default: return '未知';
    }
  };

  if (user?.role !== 'admin') {
    return (
      <div className="admin-panel">
        <h1>管理后台</h1>
        <div className="error-message">您没有权限访问此页面</div>
      </div>
    );
  }

  return (
    <div className="admin-panel">
      <h1>管理后台</h1>
      
      <div className="admin-tabs">
        <button 
          className={`tab-btn ${activeTab === 'users' ? 'active' : ''}`}
          onClick={() => setActiveTab('users')}
        >
          用户管理
        </button>
        <button 
          className={`tab-btn ${activeTab === 'points' ? 'active' : ''}`}
          onClick={() => setActiveTab('points')}
        >
          积分记录
        </button>
        <button 
          className={`tab-btn ${activeTab === 'tasks' ? 'active' : ''}`}
          onClick={() => setActiveTab('tasks')}
        >
          任务管理
        </button>
        <button 
          className={`tab-btn ${activeTab === 'workflows' ? 'active' : ''}`}
          onClick={() => setActiveTab('workflows')}
        >
          工作流管理
        </button>
      </div>
      
      {loading ? (
        <div className="loading">加载中...</div>
      ) : (
        <div className="admin-content">
          {activeTab === 'users' && (
            <div className="users-tab">
              <h2>用户列表</h2>
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>邮箱</th>
                    <th>积分</th>
                    <th>角色</th>
                    <th>注册时间</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map(user => (
                    <tr key={user.id}>
                      <td>{user.id}</td>
                      <td>{user.username}</td>
                      <td>{user.email}</td>
                      <td>{user.points}</td>
                      <td>{user.role === 1 ? '管理员' : '普通用户'}</td>
                      <td>{user.createTime}</td>
                      <td>
                        <button className="btn btn-small btn-secondary">编辑</button>
                        <button className="btn btn-small btn-warning">充值</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          
          {activeTab === 'points' && (
            <div className="points-tab">
              <h2>积分记录</h2>
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>用户ID</th>
                    <th>积分变化</th>
                    <th>类型</th>
                    <th>原因</th>
                    <th>时间</th>
                  </tr>
                </thead>
                <tbody>
                  {pointsRecords.map(record => (
                    <tr key={record.id}>
                      <td>{record.id}</td>
                      <td>{record.userId}</td>
                      <td className={record.pointsChange > 0 ? 'positive' : 'negative'}>
                        {record.pointsChange > 0 ? '+' : ''}{record.pointsChange}
                      </td>
                      <td>{getRecordTypeText(record.type)}</td>
                      <td>{record.reason}</td>
                      <td>{record.createTime}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          
          {activeTab === 'tasks' && (
            <div className="tasks-tab">
              <h2>任务管理</h2>
              <p>任务管理功能待实现</p>
            </div>
          )}
          
          {activeTab === 'workflows' && (
            <div className="workflows-tab">
              <h2>工作流管理</h2>
              <p>工作流管理功能待实现</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default AdminPanel;