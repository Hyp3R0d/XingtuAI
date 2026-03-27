package com.xingtuai.listener;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xingtuai.entity.User;
import com.xingtuai.entity.WorkflowTemplate;
import com.xingtuai.mapper.UserMapper;
import com.xingtuai.mapper.WorkflowTemplateMapper;
import com.xingtuai.common.enums.TaskTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class StartupListener implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WorkflowTemplateMapper workflowTemplateMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Value("${app.default-admin-username:admin}")
    private String defaultAdminUsername;
    
    @Value("${app.default-admin-password:admin123}")
    private String defaultAdminPassword;
    
    @Override
    public void run(String... args) throws Exception {
        // 创建默认管理员用户
        createDefaultAdminUser();
        
        // 创建默认工作流模板
        createDefaultWorkflows();
    }
    
    private void createDefaultAdminUser() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, defaultAdminUsername);
        User existingUser = userMapper.selectOne(wrapper);
        
        if (existingUser == null) {
            User adminUser = new User();
            adminUser.setUsername(defaultAdminUsername);
            adminUser.setPassword(passwordEncoder.encode(defaultAdminPassword));
            adminUser.setEmail("admin@xingtuai.com");
            adminUser.setPoints(10000); // 管理员初始10000积分
            adminUser.setRole(1); // 管理员角色
            adminUser.setVersion(0);
            userMapper.insert(adminUser);
            System.out.println("创建默认管理员用户: " + defaultAdminUsername);
        }
    }
    
    private void createDefaultWorkflows() {
        // 检查是否已存在工作流模板
        if (workflowTemplateMapper.selectCount(null) == 0) {
            // 创建文生图工作流模板
            createWorkflowTemplate(
                "基础文生图", 
                TaskTypeEnum.TEXT_TO_IMAGE.getCode(), 
                getDefaultTextToImageWorkflow()
            );
            
            // 创建图生图工作流模板
            createWorkflowTemplate(
                "基础图生图", 
                TaskTypeEnum.IMAGE_TO_IMAGE.getCode(), 
                getDefaultImageToImageWorkflow()
            );
            
            System.out.println("创建默认工作流模板完成");
        }
    }
    
    private void createWorkflowTemplate(String name, Integer taskType, String templateJson) {
        WorkflowTemplate template = new WorkflowTemplate();
        template.setName(name);
        template.setTaskType(taskType);
        template.setTemplateJson(templateJson);
        template.setStatus(1); // 启用
        workflowTemplateMapper.insert(template);
    }
    
    private String getDefaultTextToImageWorkflow() {
        return """
        {
          "3": {
            "inputs": {
              "seed": 12345,
              "steps": 20,
              "cfg": 7.0,
              "sampler_name": "euler",
              "scheduler": "normal",
              "denoise": 1.0,
              "model": [
                "4",
                0
              ],
              "positive": [
                "6",
                0
              ],
              "negative": [
                "7",
                0
              ],
              "latent_image": [
                "5",
                0
              ]
            },
            "class_type": "KSampler",
            "_meta": {
              "title": "K采样器"
            }
          },
          "4": {
            "inputs": {
              "ckpt_name": "model.safetensors"
            },
            "class_type": "CheckpointLoaderSimple",
            "_meta": {
              "title": "加载检查点"
            }
          },
          "5": {
            "inputs": {
              "width": 512,
              "height": 512,
              "batch_size": 1
            },
            "class_type": "EmptyLatentImage",
            "_meta": {
              "title": "空潜在图像"
            }
          },
          "6": {
            "inputs": {
              "text": "PLACEHOLDER_PROMPT",
              "clip": [
                "4",
                1
              ]
            },
            "class_type": "CLIPTextEncode",
            "_meta": {
              "title": "正面提示词"
            }
          },
          "7": {
            "inputs": {
              "text": "PLACEHOLDER_NEGATIVE_PROMPT",
              "clip": [
                "4",
                1
              ]
            },
            "class_type": "CLIPTextEncode",
            "_meta": {
              "title": "负面提示词"
            }
          },
          "8": {
            "inputs": {
              "samples": [
                "3",
                0
              ],
              "vae": [
                "4",
                2
              ]
            },
            "class_type": "VAEDecode",
            "_meta": {
              "title": "VAE解码"
            }
          },
          "9": {
            "inputs": {
              "filename_prefix": "ComfyUI",
              "images": [
                "8",
                0
              ]
            },
            "class_type": "SaveImage",
            "_meta": {
              "title": "保存图像"
            }
          }
        }
        """;
    }
    
    private String getDefaultImageToImageWorkflow() {
        return """
        {
          "1": {
            "inputs": {
              "image": "input.png",
              "upload": "image"
            },
            "class_type": "LoadImage",
            "_meta": {
              "title": "加载图像"
            }
          },
          "3": {
            "inputs": {
              "seed": 12345,
              "steps": 20,
              "cfg": 7.0,
              "sampler_name": "euler",
              "scheduler": "normal",
              "denoise": 0.7,
              "model": [
                "4",
                0
              ],
              "positive": [
                "6",
                0
              ],
              "negative": [
                "7",
                0
              ],
              "latent_image": [
                "10",
                0
              ]
            },
            "class_type": "KSampler",
            "_meta": {
              "title": "K采样器"
            }
          },
          "4": {
            "inputs": {
              "ckpt_name": "model.safetensors"
            },
            "class_type": "CheckpointLoaderSimple",
            "_meta": {
              "title": "加载检查点"
            }
          },
          "6": {
            "inputs": {
              "text": "PLACEHOLDER_PROMPT",
              "clip": [
                "4",
                1
              ]
            },
            "class_type": "CLIPTextEncode",
            "_meta": {
              "title": "正面提示词"
            }
          },
          "7": {
            "inputs": {
              "text": "PLACEHOLDER_NEGATIVE_PROMPT",
              "clip": [
                "4",
                1
              ]
            },
            "class_type": "CLIPTextEncode",
            "_meta": {
              "title": "负面提示词"
            }
          },
          "8": {
            "inputs": {
              "samples": [
                "3",
                0
              ],
              "vae": [
                "4",
                2
              ]
            },
            "class_type": "VAEDecode",
            "_meta": {
              "title": "VAE解码"
            }
          },
          "9": {
            "inputs": {
              "filename_prefix": "ComfyUI",
              "images": [
                "8",
                0
              ]
            },
            "class_type": "SaveImage",
            "_meta": {
              "title": "保存图像"
            }
          },
          "10": {
            "inputs": {
              "pixels": [
                "1",
                0
              ],
              "vae": [
                "4",
                2
              ]
            },
            "class_type": "VAEEncode",
            "_meta": {
              "title": "VAE编码"
            }
          }
        }
        """;
    }
}