
echo -e "\n-----------------------------------"
dir=$PWD
name="backend"
echo "启动 hs-$name"
docker run -d -it --privileged=true --restart=always \
  --network znsxnet --network-alias "hsrg-$name" \
  -p 28000:5005/tcp \
  -p 280:80/tcp \
  -v "/etc/localtime":/etc/localtime \
  -v "/usr/bin/docker":/usr/bin/docker \
  -v "/var/run/docker.sock":/var/run/docker.sock \
  -v "$dir/start.sh":/docker-entrypoint.sh \
  -v "$dir":/opt/app/ \
  -e TZ=Asia/Shanghai \
  -e LANG="C.utf8" \
  --name "hs-$name" \
  hsrg-jdk:21

