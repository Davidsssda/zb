<template>  
    <el-card class="box-card">
        <div id="timeline" >
            <div class="timecenter" v-if="show">    
                <div class="timeline-box" ref="div0" @mouseover="mouse(0)" @mouseleave="mousel(0)">
                    <div class="header"><img ref="img0" src="../../assets/data/icon_on1.png"></div>
                    <router-link :to="{ name: 'RiskLiability', params: {riskCode:riskCode}}">
                        <h3><el-link type="primary">险种责任信息配置</el-link></h3>
                    </router-link>
                    <p v-if="data_1.configStepStatus==1" class="check"><i class="el-icon-check"></i>配置完成</p>
                    <p v-if="data_1.configStepStatus==2" class="close"><i class="el-icon-close"></i>无需配置</p>
                    <p v-if="data_1.configStepStatus==3" class="loading"><i class="el-icon-loading"></i>待配置</p>
                </div>
                
                <div class="timeline-box" ref="div1" @mouseover="mouse(1)" @mouseleave="mousel(1)">
                    <div class="header"><img ref="img1" src="../../assets/data/icon_on2.png"></div>
                    <router-link :to="{ name: 'RiskLiabilityMapping', params: {riskCode:riskCode}}">
                        <h3><el-link type="primary">再保责任映射配置</el-link></h3>
                    </router-link>
                    <p v-if="data_2.configStepStatus==1" class="check"><i class="el-icon-check"></i>配置完成</p>
                    <p v-if="data_2.configStepStatus==2" class="close"><i class="el-icon-close"></i>无需配置</p>
                    <p v-if="data_2.configStepStatus==3" class="loading"><i class="el-icon-loading"></i>待配置</p>
                </div>   
                
                <div class="timeline-box" ref="div2" @mouseover="mouse(2)" @mouseleave="mousel(2)">
                    <div class="header"><img ref="img2" src="../../assets/data/icon_on3.png"></div>
                    <router-link :to="{ name: 'Associated', params: {riskCode:riskCode}}">
                        <h3><el-link type="primary">算法关联配置</el-link></h3>
                    </router-link>
                    <p v-if="data_3.configStepStatus==1" class="check"><i class="el-icon-check"></i>配置完成</p>
                    <p v-if="data_3.configStepStatus==2" class="close"><i class="el-icon-close"></i>无需配置</p>
                    <p v-if="data_3.configStepStatus==3" class="loading"><i class="el-icon-loading"></i>待配置</p>
                </div>
                
                <div class="timeline-box" ref="div3" @mouseover="mouse(3)" @mouseleave="mousel(3)">
                    <div class="header"><img ref="img3" src="../../assets/data/icon_on4.png"></div>
                    <router-link :to="{ path: '/cedeoutInfo/contract'}">
                        <h3><el-link type="primary">原始合同配置</el-link></h3>
                    </router-link>
                    <p v-if="data_4.configStepStatus==1" class="check"><i class="el-icon-check"></i>配置完成</p>
                    <p v-if="data_4.configStepStatus==2" class="close"><i class="el-icon-close"></i>无需配置</p>
                    <p v-if="data_4.configStepStatus==3" class="loading"><i class="el-icon-loading"></i>待配置</p>
                </div>
                <div class="timeline-box" ref="div4" @mouseover="mouse(4)" @mouseleave="mousel(4)">
                    <div class="header"><img ref="img4" src="../../assets/data/icon_on5.png"></div>
                    <router-link :to="{ path: '/cedeoutInfo/programme'}">
                        <h3><el-link type="primary">再保方案配置</el-link></h3>
                    </router-link>
                    <p v-if="data_5.configStepStatus==1" class="check"><i class="el-icon-check"></i>配置完成</p>
                    <p v-if="data_5.configStepStatus==2" class="close"><i class="el-icon-close"></i>无需配置</p>
                    <p v-if="data_5.configStepStatus==3" class="loading"><i class="el-icon-loading"></i>待配置</p>
                </div>
                <div class="timeline_div">
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <!-- <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div>
                    <div></div> -->
                </div>
            </div>
            <div v-else>
                <el-empty description="暂无配置"></el-empty>
            </div>
        </div>
    </el-card>

</template>

<script>
export default {
 props: {
   list: {
      type: Array,
      default: []
    },
    riskCode:{
        type:String,
        default:''
    }
 },
 data() {
   return {
     odiv_t:null,
     odiv:null,
     odiv_length:0,
     odiv_length:0,
     num:0,
     wheel:null,
     timeline_box:null,
     timelenght:0,
     ln:0,
     data_1:{},
     data_2:{},
     data_3:{},
     data_4:{},
     data_5:{},
     show:false
   }
 },
 mounted () {
   this.odiv_t = document.querySelector('.timeline_div')
   this.odiv = document.querySelectorAll('.timeline_div div')
   this.timeline_box = document.querySelectorAll('.timeline-box')
   this.odiv_length =this.odiv.length
   this.timelenght =this.timeline_box.length
 },
 methods: {
  init(){
        for(var i=0;i<this.odiv_length;i++){
            if(i%4==0){
                this.odiv[i].className='f-border';
            }
            var n=parseInt( i / 4) % 2==0?this.num++:this.num--
            this.wheel=this.odiv_t.offsetHeight/5*n
            this.odiv[i].style.transform='translateY('+this.wheel+'px)';
            this.handlechange(i,this)
        }
   },
   handlechange(i,_this){
    setTimeout(function(){
      _this.odiv[_this.ln].classList.remove('active');
      _this.odiv[i].classList.add('active'); 
      _this.ln = i;
      if(i==_this.odiv_length-1){
        setTimeout(function(){
          _this.odiv[i].classList.remove('active');
        },500)
      }
      _this.timeline_box[parseInt(i/4)].style.opacity= 1;  
      _this.timeline_box[parseInt(i/4)].style.transform='scaleX(1)';
    },150*i)
   },
   mouse(i){
    this.$refs[`div${i}`].style.transform=i%2?'translateY(10px)':'translateY(-10px)'
    this.$refs[`img${i}`].style.transform='rotate(360deg)' ; 
   },
   mousel(i){
    this.$refs[`div${i}`].style.transform='translateY(0)';
    this.$refs[`img${i}`].style.transform='rotate(0)' ; 
   },
 },
 watch: {
   list:{
     deep: true,
     immediate: true,
     handler(){
        this.show = false 
        if(this.list.length){
            this.num=0,
            this.wheel=null,
            this.ln=0,
            this.show = true
            for(var i=0;i<this.odiv_length;i++){
                this.timeline_box[parseInt(i/4)].style.opacity= 0;  
                this.timeline_box[parseInt(i/4)].style.transform='scaleX(0)';
            }
            setTimeout(()=>{
                this.odiv_t = document.querySelector('.timeline_div')
                this.odiv = document.querySelectorAll('.timeline_div div')
                this.timeline_box = document.querySelectorAll('.timeline-box')
                this.odiv_length =this.odiv.length
                this.timelenght =this.timeline_box.length
                this.data_1 = this.list[0]||{}
                this.data_2 = this.list[1]||{}
                this.data_3 = this.list[2]||{}
                this.data_4 = this.list[3]||{}
                this.data_5 = this.list[4]||{}
                this.$nextTick(() => {
                    this.init()
                    this.$forceUpdate()
                })
            },200)  
            
        }
    }
   }
 }
}
</script>

<style scoped >
h3,p{ margin: 0; padding: 0;}
body{padding: 0; margin: 0;}
h3{text-align: center;}
h3 .el-link{font-size: 18px; font-weight: normal; margin: 15px 0 10px; padding-top: 35px;  font-family: "Hiragino Sans GB";}
p{margin-bottom: 5px;  color: #999; text-align: center;}
#timeline{
    width: 1200px;
    margin: 50px auto;

}
.timecenter{
    position: relative;
    display: inline-block;
    height: 600px;
    width: 100%;
}
.timeline-box{
   width: 160px;
   height: 160px;
   box-shadow: 0 0 5px 2px rgba(135,135,135, 0.15);
   position: absolute;
   left: 0;
   right: 0;
   background-color: #FFF;
   z-index: 1;
   border-radius: 10px;
   opacity: 0;
   transition: 0.25s;
  
   transform: scaleX(0);
}
.timeline-box:nth-child(odd){
    top: 65px;
}
.timeline-box:nth-child(even){
    bottom: 65px;
}

.timeline-box::before{
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    bottom: 0;
    right: 0;
    background: #FFF;
      border-radius: 10px;
    z-index: -1;
}
.timeline-box::after{
    content: "";
    width: 15px;
    height:15px;
    position: absolute;

    left: 50%;
    background-color: #FFF;
    transform:translateX(-50%)rotate(45deg);
    box-shadow: 0 0 5px 2px rgba(135,135,135, 0.15);
    z-index: -2;

}




.timeline-box:nth-child(odd)::after{
    bottom:-7.5px;
}
.timeline-box:nth-child(even)::after{
    top:-7.5px;
}
.timeline-box:nth-child(1)
{
    left: 0px;
}
.timeline-box:nth-child(2)
{
    left: 260px;
}
.timeline-box:nth-child(3)
{
    left: 520px;
}
.timeline-box:nth-child(4)
{
    left: 780px;
}
.timeline-box:nth-child(5)
{
    left: 1040px;
}

.header{
    width: 70px;
    height: 70px;

    position: absolute;
    left: 50%;
   
    margin-left: -35px;
   
    display: flex;
    justify-content: center;
    text-anchor: middle;
    background-color: #FFF;
    padding:10px;
    border-radius: 50%;;
    box-sizing: border-box;

}

.timeline-box:nth-child(odd) .header{
    top: -35px;
}
.timeline-box:nth-child(even) .header{
     bottom: -35px;
}
.header::before{
    content: "";
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: 0;
    
    border-radius: 50%;;
    box-shadow: 0 0 5px 2px rgba(135,135,135, 0.15);
    z-index: -2;
}
.header i{
    width: 100%;
    height: 100%;
    border-radius: 50%;
    transition: 0.5s;
    display: block;
}


.timeline_div{
    width: 1050px; 
    height: 90px; 
    position: absolute;


    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    top: 0;
    
    margin: auto;
    display: flex;
    justify-content: space-between;
    
}
.timeline_div div{
    width: 10px;
    height: 10px;
    border-radius: 50%;
    background: #ffae12;

}
.f-border{
    border-color: #fff;
    box-shadow: 0 0 8px rgba(0, 0, 0, .2);

}
.active{
   border:5px;
   border-color: #fff;
   box-shadow: 0 0 10px 3px #ffae12;
}
.check{
    color: #38b03f;
    font-size: 18px;
}
.check i{
    font-size: 16px;
}
.close {
    font-size: 18px;
}
.close i{
    font-size: 16px;
}

.loading{
    color: #ea644a;
    font-size: 18px;
}
.loading i{
    font-size: 16px;
}
</style>