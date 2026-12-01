#include <jni.h>
#include <cerrno>
#include <atomic>
#include <csignal>
#include <cstring>
#include <memory>
#include <mutex>
#include <string>
#include <unordered_map>
#include <sys/wait.h>
#include <unistd.h>
#include <fcntl.h>

namespace {
struct Child {
    pid_t pid=-1; int input=-1,output=-1;
    std::mutex writer;
    std::atomic<bool> active{true};
    ~Child(){if(input>=0)close(input);if(output>=0)close(output);}
};
std::mutex registryLock;
std::unordered_map<jlong,std::shared_ptr<Child>> registry;
std::atomic<jlong> next{1};
std::shared_ptr<Child> get(jlong id){std::lock_guard<std::mutex> l(registryLock);auto i=registry.find(id);return i==registry.end()?nullptr:i->second;}
bool writeAll(int fd,const char* p,size_t size){while(size){ssize_t n=write(fd,p,size);if(n<0){if(errno==EINTR)continue;return false;}if(n==0)return false;p+=n;size-=static_cast<size_t>(n);}return true;}
}
extern "C" JNIEXPORT jlong JNICALL Java_dev_stockingfish_app_NativeEnginePipe_open(JNIEnv* env,jclass,jstring executable){
    const char* path=env->GetStringUTFChars(executable,nullptr);if(!path)return 0;
    int toChild[2],fromChild[2];signal(SIGPIPE,SIG_IGN);
    if(pipe2(toChild,O_CLOEXEC)){env->ReleaseStringUTFChars(executable,path);return 0;}
    if(pipe2(fromChild,O_CLOEXEC)){close(toChild[0]);close(toChild[1]);env->ReleaseStringUTFChars(executable,path);return 0;}
    pid_t pid=fork();
    if(pid==0){dup2(toChild[0],STDIN_FILENO);dup2(fromChild[1],STDOUT_FILENO);dup2(fromChild[1],STDERR_FILENO);close(toChild[0]);close(toChild[1]);close(fromChild[0]);close(fromChild[1]);execl(path,path,static_cast<char*>(nullptr));_exit(127);}
    env->ReleaseStringUTFChars(executable,path);close(toChild[0]);close(fromChild[1]);
    if(pid<0){close(toChild[1]);close(fromChild[0]);return 0;}
    auto child=std::make_shared<Child>();child->pid=pid;child->input=toChild[1];child->output=fromChild[0];
    fcntl(child->output,F_SETFL,fcntl(child->output,F_GETFL)|O_NONBLOCK);
    jlong id=next++;{std::lock_guard<std::mutex> l(registryLock);registry[id]=child;}return id;
}
extern "C" JNIEXPORT jboolean JNICALL Java_dev_stockingfish_app_NativeEnginePipe_write(JNIEnv* env,jclass,jlong id,jstring line){
    auto child=get(id);if(!child||!child->active)return JNI_FALSE;
    const char* p=env->GetStringUTFChars(line,nullptr);if(!p)return JNI_FALSE;
    bool ok;{std::lock_guard<std::mutex> lock(child->writer);ok=child->active&&writeAll(child->input,p,strlen(p));}
    env->ReleaseStringUTFChars(line,p);return ok?JNI_TRUE:JNI_FALSE;
}
extern "C" JNIEXPORT jstring JNICALL Java_dev_stockingfish_app_NativeEnginePipe_receive(JNIEnv* env,jclass,jlong id){
    auto child=get(id);if(!child)return nullptr;std::string line;char ch;
    while(child->active){
        ssize_t n=read(child->output,&ch,1);
        if(n==1){if(ch=='\n')return env->NewStringUTF(line.c_str());if(ch!='\r'&&line.size()<65536)line.push_back(ch);continue;}
        if(n==0)return nullptr;if(errno==EINTR)continue;
        if(errno==EAGAIN||errno==EWOULDBLOCK){usleep(1000);continue;}return nullptr;
    }
    return nullptr;
}
extern "C" JNIEXPORT void JNICALL Java_dev_stockingfish_app_NativeEnginePipe_terminate(JNIEnv*,jclass,jlong id){
    std::shared_ptr<Child> child;
    {std::lock_guard<std::mutex> lock(registryLock);auto i=registry.find(id);if(i==registry.end())return;child=i->second;registry.erase(i);}
    child->active=false;
    // Descriptor lifetime follows shared ownership: a concurrent reader cannot read a reused fd.
    if(child->pid>0){kill(child->pid,SIGTERM);int status;
        for(int i=0;i<100;i++){pid_t result=waitpid(child->pid,&status,WNOHANG);if(result==child->pid||result<0)return;usleep(1000);}
        kill(child->pid,SIGKILL);while(waitpid(child->pid,&status,0)<0&&errno==EINTR){}
    }
}
