import React, { useState } from 'react';
import { useAuth } from '../contexts/AuthContext';
import '../App.css';

const TaskSubmission: React.FC = () => {
  const { user } = useAuth();
  const [taskType, setTaskType] = useState(1);
  const [prompt, setPrompt] = useState('');
  const [negativePrompt, setNegativePrompt] = useState('');
  const [imageUrl, setImageUrl] = useState('');
  const [poseUrl, setPoseUrl] = useState('');
  const [width, setWidth] = useState(512);
  const [height, setHeight] = useState(512);
  const [steps, setSteps] = useState(20);
  const [cfgScale, setCfgScale] = useState(7.0);
  const [seed, setSeed] = useState(-1);
  const [priority, setPriority] = useState(1);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [message, setMessage] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsSubmitting(true);
    setMessage('');

    try {
      // 构建请求体
      const requestBody = {
        taskType,
        prompt,
        negativePrompt,
        imageUrl: taskType === 2 || taskType === 3 || taskType === 6 ? imageUrl : undefined,
        poseUrl: taskType === 3 ? poseUrl : undefined,
        width,
        height,
        steps,
        cfgScale,
        seed,
        priority
      };

      // 模拟API调用
      // 在实际应用中，这里应该调用API提交任务
      setTimeout(() => {
        setMessage('任务提交成功！');
        setIsSubmitting(false);
      }, 1000);
    } catch (error) {
      console.error('提交任务失败:', error);
      setMessage('提交任务失败，请重试');
      setIsSubmitting(false);
    }
  };

  return (
    <div className="task-submission">
      <h1>提交AI任务</h1>
      
      {message && <div className={`message ${message.includes('成功') ? 'success' : 'error'}`}>{message}</div>}
      
      <form onSubmit={handleSubmit} className="task-form">
        <div className="form-row">
          <div className="form-group">
            <label htmlFor="taskType">任务类型:</label>
            <select 
              id="taskType" 
              value={taskType} 
              onChange={(e) => setTaskType(parseInt(e.target.value))}
            >
              <option value={1}>文生图</option>
              <option value={2}>图生图</option>
              <option value={3}>姿势生图</option>
              <option value={4}>图片高清修复</option>
              <option value={5}>文生视频</option>
              <option value={6}>图生视频</option>
            </select>
          </div>
          
          <div className="form-group">
            <label htmlFor="priority">优先级:</label>
            <select 
              id="priority" 
              value={priority} 
              onChange={(e) => setPriority(parseInt(e.target.value))}
            >
              <option value={0}>低</option>
              <option value={1}>中</option>
              <option value={2}>高</option>
            </select>
          </div>
        </div>
        
        <div className="form-group">
          <label htmlFor="prompt">提示词 (Prompt):</label>
          <textarea
            id="prompt"
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
            placeholder="请输入描述，如：一只可爱的猫在花园里"
            rows={3}
            required
          />
        </div>
        
        <div className="form-group">
          <label htmlFor="negativePrompt">负面提示词 (Negative Prompt):</label>
          <textarea
            id="negativePrompt"
            value={negativePrompt}
            onChange={(e) => setNegativePrompt(e.target.value)}
            placeholder="请输入不希望出现的内容，如：低质量，模糊"
            rows={2}
          />
        </div>
        
        {(taskType === 2 || taskType === 3 || taskType === 6) && (
          <div className="form-group">
            <label htmlFor="imageUrl">图片URL:</label>
            <input
              type="text"
              id="imageUrl"
              value={imageUrl}
              onChange={(e) => setImageUrl(e.target.value)}
              placeholder="请输入图片URL"
            />
          </div>
        )}
        
        {taskType === 3 && (
          <div className="form-group">
            <label htmlFor="poseUrl">姿势图URL:</label>
            <input
              type="text"
              id="poseUrl"
              value={poseUrl}
              onChange={(e) => setPoseUrl(e.target.value)}
              placeholder="请输入姿势图URL"
            />
          </div>
        )}
        
        <div className="form-row">
          <div className="form-group">
            <label htmlFor="width">宽度:</label>
            <input
              type="number"
              id="width"
              value={width}
              onChange={(e) => setWidth(parseInt(e.target.value))}
              min="64"
              max="2048"
            />
          </div>
          
          <div className="form-group">
            <label htmlFor="height">高度:</label>
            <input
              type="number"
              id="height"
              value={height}
              onChange={(e) => setHeight(parseInt(e.target.value))}
              min="64"
              max="2048"
            />
          </div>
        </div>
        
        <div className="form-row">
          <div className="form-group">
            <label htmlFor="steps">步数:</label>
            <input
              type="number"
              id="steps"
              value={steps}
              onChange={(e) => setSteps(parseInt(e.target.value))}
              min="1"
              max="100"
            />
          </div>
          
          <div className="form-group">
            <label htmlFor="cfgScale">CFG Scale:</label>
            <input
              type="number"
              id="cfgScale"
              value={cfgScale}
              onChange={(e) => setCfgScale(parseFloat(e.target.value))}
              step="0.1"
              min="1"
              max="20"
            />
          </div>
        </div>
        
        <div className="form-group">
          <label htmlFor="seed">随机种子 (-1表示随机):</label>
          <input
            type="number"
            id="seed"
            value={seed}
            onChange={(e) => setSeed(parseInt(e.target.value))}
          />
        </div>
        
        <button 
          type="submit" 
          className="btn btn-primary" 
          disabled={isSubmitting}
        >
          {isSubmitting ? '提交中...' : '提交任务'}
        </button>
      </form>
      
      <div className="cost-estimation">
        <h3>积分预估</h3>
        <ul>
          <li>文生图: 10积分</li>
          <li>图生图: 15积分</li>
          <li>姿势生图: 20积分</li>
          <li>图片高清修复: 8积分</li>
          <li>文生视频: 50积分</li>
          <li>图生视频: 40积分</li>
        </ul>
        <p>当前积分余额: {user ? 100 : 0}</p>
      </div>
    </div>
  );
};

export default TaskSubmission;