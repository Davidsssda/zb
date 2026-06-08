<template>
<el-dialog :visible.sync="tinymceDiaShow" :title="title" @close="close" custom-class="tiny-dialog" width="1200px" append-to-body>
  <div style="text-align:right;margin-bottom: 10px;">
    <el-button @click="clear" size="mini" :disabled="disabled" type="warning">清空公式内容</el-button>
    <el-button size="mini" type="primary" :disabled="disabled" @click="confirm">确定</el-button>
  </div>
  <slot></slot>
  <div v-if="isShowRule">
    <div class="tinymce-box">
      <Editor
        v-if="tinymceDiaShow"
        id="myedit"
        v-model="myValue"
        tag-name="div"
        :init="init"
        :disabled="disabled"
        @click="onClick">
      </Editor>
      <!-- 公式：{{formula}} -->
      <div class="params-conf">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="conf-container">
              <div class="titleT">
                <span style="margin-right :10px;">参数列表</span>
                <!-- <el-radio-group v-model="paramsType">
                  <el-radio
                    v-for="i in paramsListT"
                    :key="i.type"
                    :label="i.type">{{i.name}} 
                  </el-radio>
                </el-radio-group> -->
              </div>
              <el-input
                placeholder="输入关键字进行过滤"
                v-model="filterText">
              </el-input>
              <div class="content" style="height:80%" v-for="D in paramsListT" :key="D.type+'_DIV'" v-show="D.type == paramsType">
                <el-tree :data="D.treeData" :ref="'eltree_'+D.type" :filter-node-method="filterNode" @node-click="handleNodeClick">
                   <span class="custom-tree-node" slot-scope="{ node, data }">
                    <el-tooltip v-if="node.level == 3" effect="dark" :content="data[D.props.value]+'-'+data[D.props.label]" placement="top">
                      <span class="node">{{ data[D.props.label] }}</span>
                    </el-tooltip>
                    <span v-else >{{ data[D.props.label] }}</span>
                    <span v-if="D.nodeDiyContent.type == 'SELECT'" class="diy">
                      <el-select v-model="data.nodeDiyValue" value-key="value" @change="val=>{nodeDiyChange(val,data,node)}" placeholder="取数规则" size="mini" style="width:130px">
                        <el-option :label="n.label" :value="n" v-for="n in D.nodeDiyContent.options" :key="n.value"></el-option>
                      </el-select>
                    </span>
                  </span>
                </el-tree>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="conf-container">
              <div class="titleT">运算符与运算逻辑列表</div>
              <div class="content" style="height:90%">
                <div  v-for="(group,group_idx) in funcList" :key="group_idx">
                  <div class="item" @mouseenter="itemMouseenter(i)" @mouseleave="itemMouseleave"
                    v-for="(i,idx) in group.children" :key="idx" @click="addTag(i,i.type)">
                    <div class="name">{{i.name}}</div>
                    <div class="type" :style="typeColors.find(x=>x.name==i.dataType)?typeColors.find(x=>x.name==i.dataType).typeStyle:''">
                      {{i.dataTypeName}}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="conf-container desc">
              <div class="title">说明</div>
              <div class="content">
                <div v-html="descContent"></div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</el-dialog>

  
</template>

<script>
import confContent from "./conf";
// 文档 http://tinymce.ax-z.cn/
// 引入组件
import tinymce from 'tinymce/tinymce' // tinymce默认hidden，不引入不显示
import Editor from '@tinymce/tinymce-vue'
import "tinymce/themes/silver"; //编辑器主题，不引入则报错
import "tinymce/icons/default"; //引入编辑器图标icon，不引入则不显示对应图标
// 引入富文本编辑器主题的js和css
// import 'tinymce/skins/content/default/content.css'
// import 'tinymce/themes/silver/theme.min.js'
// import 'tinymce/icons/default/icons' // 解决了icons.js 报错Unexpected token '<'

// 编辑器插件plugins
// 更多插件参考：https://www.tiny.cloud/docs/plugins/
import 'tinymce/plugins/image'// 插入上传图片插件
import 'tinymce/plugins/media'// 插入视频插件
import 'tinymce/plugins/table'// 插入表格插件
import 'tinymce/plugins/lists'// 列表插件
import 'tinymce/plugins/wordcount'// 字数统计插件
import 'tinymce/plugins/link'
import 'tinymce/plugins/code'
import 'tinymce/plugins/preview'
import 'tinymce/plugins/fullscreen'
import 'tinymce/plugins/help'
export default {
  components: {
    Editor
  },
  name: 'Tinymce',
  props: {
    title: {
      type: String,
      default: "编辑公式"
    },
    isShowRule: {
      type: Boolean,
      default: true
    },
    // tree_data:{
    //   type:Array,
    //   default:function() {
    //     return []
    //   }
    // },
    // props:{
    //   type:Object,
    //   default:function(){
    //     return{
    //       //显示定义参数
    //       label:'label',
    //       value:'value',
    //       //数据处理定义参数
    //       // children:'children',
    //       id:'id',
    //       parentId:'parentId',
    //     }
    //   }
    // },
    // //树节点自定义内容
    // nodeDiyContent:{
    //   type:Object,
    //   default:function(){
    //     return{
    //     }
    //   }
    // },
    paramsList:{
      type:Array,
      default:function() {
        return [
          {
            type:'', //数据类型 科目/计量.... 
            name:'',
            props:{
              label:'', //树形结构显示字段
              value:'',  //树形结构值字段
              id:'',//非树形结构数据不传id
              parentId:'',
            },
            treeDataSource:[],//原始数据
            nodeDiyContent:{  // 树形自定义内容
              type:'SELECT', // 树形自定义内容类型
              options:[  // 树形自定义内容数据
              ]
            }
          },
        ]
      }
    },
    // 默认的富文本内容
    value: {
      type: String,
      default: ''
    },
    // 基本路径，默认为空根目录，如果你的项目发布后的地址为目录形式，
    // 即abc.com/tinymce，baseUrl需要配置成tinymce，不然发布后资源会找不到
    baseUrl: {
      type: String,
      default: window.location.origin ? window.location.origin : ''
    },
    //显示
    tinymceDia: {
      type: Boolean,
      default: false
    },
    plugins: {
      type: [String, Array],
      default: "",
    },
    disabled: {
      type: Boolean,
      default: false,
    },
    toolbar: {
      type: [String, Array],
      default: 
       "fullscreen undo redo restoredraft | cut copy paste pastetext | forecolor backcolor bold italic underline strikethrough link anchor | alignleft aligncenter alignright alignjustify outdent indent ",
    }
  },
  data () {
    return {
      paramsType:'',
      filterText: '',
      tinymceDiaShow:false,
      treeData:[],
      init: {
        language_url: `${this.baseUrl}${process.env.NODE_ENV=='development'?'':'/web'}/tinymce/langs/zh_CN.js`,
        language: 'zh_CN',
        skin_url: `${this.baseUrl}${process.env.NODE_ENV=='development'?'':'/web'}/tinymce/skins/ui/oxide`,
        // skin_url: 'tinymce/skins/ui/oxide-dark', // 暗色系
        convert_urls: false,
        height: 200,
        // content_css（为编辑区指定css文件）,加上就不显示字数统计了
        // content_css: `${this.baseUrl}tinymce/skins/content/default/content.css`,
        // （指定需加载的插件）
        plugins: this.plugins,
        toolbar: false, // （自定义工具栏）
        menubar: false,
        statusbar: false, // 底部的状态栏
        // menubar: 'file edit insert view format table tools help', // （1级菜单）最上方的菜单
        branding: false, // （隐藏右下角技术支持）水印“Powered by TinyMCE”
        // 此处为图片上传处理函数，这个直接用了base64的图片形式上传图片，
        // 如需ajax上传可参考https://www.tiny.cloud/docs/configure/file-image-upload/#images_upload_handler
        images_upload_handler: (blobInfo, success, failure) => {
          const img = 'data:image/jpeg;base64,' + blobInfo.base64()
          success(img)
          console.log(failure)
        }
      },
      myValue: this.content,
      formula:'',
      typeColors:[
        {
          name: "string",
          typeStyle: { background: "#3e5ca0", color: "#fff" },
          viewStyle: {
            background: "#1e87b6",
            color: "#fff",
            padding: "3px 5px",
            borderRadius: "3px",
          },
        },
        {
          name: "date",
          typeStyle: { background: "#3e5ca0", color: "#fff" },
          viewStyle: {
            background: "#1e87b6",
            color: "#fff",
            padding: "3px 5px",
            borderRadius: "3px",
          },
        },
        {
          name: "dateTime",
          typeStyle: { background: "#3e5ca0", color: "#fff" },
          viewStyle: {
            background: "#1e87b6",
            color: "#fff",
            padding: "3px 5px",
            borderRadius: "3px",
          },
        },
        {
          name: "boolean",
          typeStyle: { background: "#3e5ca0", color: "#fff" },
          viewStyle: {
            background: "#1e87b6",
            color: "#fff",
            padding: "3px 5px",
            borderRadius: "3px",
          },
        },
        {
          name: "number",
          typeStyle: { background: "#ff7519", color: "#fff" },
          viewStyle: {
            background: "#1e87b6",
            color: "#fff",
            padding: "3px 5px",
            borderRadius: "3px",
          },
        },
        {
          name: "func",
          typeStyle: { background: "#3e5ca0", color: "#fff" },
          viewStyle: {
            color: "#871ab3",
            padding: "3px 5px",
          },
        },
      ],
      paramsListT:[],
      fieldCurCollapse:'',
      funcCurCollapse:'',
      descContent:'',
      fieldList:confContent.fieldList,
      funcList:confContent.funcList,
      viewStyle:'margin: 0px 5px 2px 5px; display: inline-block; background: #1e87b6; color: #fff; padding: 3px 5px; border-radius: 3px;'
    }
  },
  mounted () {
    tinymce.init({})
    console.log(this.init.language_url)
  },
  methods: {
    filterNode(value, data) {
      if (!value) return true;
      let props = this.paramsListT.find(
        (item) => item.type === this.paramsType
      ).props
      return data[props.label].indexOf(value) !== -1;
    },
    // 添加相关的事件，可用的事件参照文档=> https://github.com/tinymce/tinymce-vue => All available events
    // 需要什么事件可以自己增加
    onClick (e) {
      this.$emit('onClick', e, tinymce)
    },
    // 可以添加一些自己的自定义事件，如清空内容
    clear () {
      this.myValue = ''
    },
    close(){
      this.$emit('close',false)
    },
    handleNodeClick(data){
      if(this.disabled){
        return
      }
      data.dataType = 'string'
      let nodeDiyContent = this.paramsListT.find(
        (item) => item.type === this.paramsType
      )?.nodeDiyContent||{}
      if(nodeDiyContent.type&& !data.nodeDiyValue){
        this.$message.error('请选择取数规则')
        return
      }
      this.addTag(data,'field')
    },
    confirm(){
      let calculationFormulaParams=this.formula
      let calculationFormulaText=this.myValue
      this.paramsListT.forEach(i=>{
        i.treeDataSource.forEach(s=>{
           if(i.nodeDiyContent.type&&i.nodeDiyContent.options.length){
            i.nodeDiyContent.options.forEach(n=>{
              calculationFormulaParams = calculationFormulaParams.replace(
                new RegExp(`data-value="${s[i.props.value]}-${s[i.props.label]}.${n.label}">${s[i.props.label]}.${n.label}`,"g"),
                `${s[i.props.value]}`
              )
            })
          }else{
            if(s[i.props.label]){
              let label = s[i.props.label].replace(/\(/g,'\\(').replace(/\)/g,'\\)')
              calculationFormulaParams = calculationFormulaParams.replace(
                new RegExp(`data-value="${s[i.props.value]}-${label}">${label}`,"g"),
                `${s[i.props.value]}`
              )
            }
          }
        })
      })

      calculationFormulaText = calculationFormulaText&&calculationFormulaText.replace(new RegExp(`${this.viewStyle}`,"g"),'viewStyle')
      this.$emit('confirm',{
        calculationFormula:calculationFormulaParams, // 接口所需公式
        calculationUser:tinymce.editors["myedit"].getContent({'format':'text'}), //列表用户对展示公式
        calculationFormulaText:calculationFormulaText // 富文本回显字符串
      })
    },
    nodeDiyChange(val,data,node){
    },
    addTag(data, type){
      if(this.disabled){
        return
      }
      // let viewStyle =
      //   type == "field"
      //     ? this.typeColors.find((x) => x.name == data.dataType)?.viewStyle
      //     : this.typeColors.find((x) => x.name == "func")?.viewStyle;
      // let viewStyleStr = "margin:0px 5px 2px 5px;display:inline-block;";
      // Object.keys(viewStyle).map((key) => {
      //   let keyStr = key.replace(/([A-Z])/g, "-$1").toLowerCase();
      //   viewStyleStr += `${keyStr}:${viewStyle[key]};`;
      // });
      let props = this.paramsListT.find(
        (item) => item.type === this.paramsType
      ).props
      if (type == "field") {
        console.log(data)
        console.log(props)
        tinymce.editors["myedit"].insertContent(
          `
          <span style="${this.viewStyle}" 
          data-value="${data[props.value]}-${data[props.label]}${data.nodeDiyValue?'.'+data.nodeDiyValue.label:''}"
          contenteditable="false">${data[props.label]}${data.nodeDiyValue?'.'+data.nodeDiyValue.label:''}</span> 
          `
        );
      } else if (type == "func"){
        tinymce.editors["myedit"].insertContent(
          ` ${data.name}() `
        );
      }else if (type == "func-if"){
        tinymce.editors["myedit"].insertContent(
          ` if( ){ }else{ } `
        );
      }else if (type == "else-if"){
        tinymce.editors["myedit"].insertContent(
          ` if(  ){  }else if(  ){  }else{  }`
        );
      }else{
        tinymce.editors["myedit"].insertContent(
          ` ${data.name} `
        );
      }
    },
    itemMouseenter(item){
      this.descContent = item.desc;
    },
    itemMouseleave(){
      this.descContent = '';
    },
    initTreeData() {
      this.paramsListT = JSON.parse(JSON.stringify(this.paramsList))
      this.paramsListT.forEach(i=>{
        if(i.props.id&&i.props.parentId){
          i.treeData = this.handleTree(i.treeDataSource,i.props.id,i.props.parentId)
        }else{
          i.treeData = JSON.parse(JSON.stringify(i.treeDataSource))
        }
      })
    }
  },
  watch: {
    filterText(val) {
      this.$refs[`eltree_${this.paramsType}`][0].filter(val);
    },
    value (newValue) {
      if(!newValue){
        this.clear()
      }else{
        this.myValue = this.value.replace(/(viewStyle)/g,this.viewStyle);
      }
      this.paramsListT = JSON.parse(JSON.stringify(this.paramsList))
      this.paramsListT.forEach(i=>{
        if(i.props.id&&i.props.parentId){
          i.treeData = this.handleTree(i.treeDataSource,i.props.id,i.props.parentId)
        }else{
          i.treeData = JSON.parse(JSON.stringify(i.treeDataSource))
        }
      })
    },
    myValue (newValue) {
      if(!newValue) return
      this.formula = newValue
      .replace(/(<span style="margin: 0px 5px 2px 5px; display: inline-block; color: #871ab3; padding: 3px 5px;" contenteditable="false">)/g,'')
      .replace(/(<span style="margin: 0px 5px 2px 5px; display: inline-block; background: #1e87b6; color: #fff; padding: 3px 5px; border-radius: 3px;" contenteditable="false">)/g,'')
      .replace(/(<span style="margin: 0px 5px 2px 5px; display: inline-block; background: #1e87b6; color: #fff; padding: 3px 5px; border-radius: 3px;" contenteditable="false")/g,'')
      .replace(/(<\/span>)/g,'')
      .replace(/(<p>)/g,'')
      .replace(/(<\/p>)/g,'')
      .replace(/(&nbsp;)/g,'')
      .replace(/(&gt;)/g,'>')
      .replace(/(&lt;)/g,'<')
    },
    tinymceDia(newV){
      this.tinymceDiaShow = newV
      this.paramsType = this.paramsList[0].type
      if(newV){
        this.initTreeData();
      }
    }
  }
}

</script>
<style lang="scss" >
.tiny-dialog{
  .el-dialog__body{
    padding-top: 10px 20px;
  }
}
</style>
<style lang="scss"  scoped>
::v-deep.el-tree{
  .el-tree-node{
    .el-tree-node__content{
      height: 30px;
      line-height: 30px;
    }
  }
}
.custom-tree-node{
  width: 100%;
  height: 30px;
  line-height: 30px;
  // display: flex;
  // justify-content: space-between;
  // align-items: center;
  .node{
    width: 362px;
    overflow: hidden;       //这个是设置隐藏的。还有其他的，例如scroll，是超出固定长度，底部显示滚动条的。
    text-overflow: ellipsis;   //这个就是设置直接隐藏掉文字，还是显示...的。当前是显示省略号。直接省略是clip
    display: inline-block;     //根据不同标签display值，有的不用加。
  }
  .diy{
    float: right;
  }
}
.params-conf {
  margin-top: 10px;
  .desc {
    .content {
      text-align: left;
      ::v-deep ul {
        .info {
          font-weight: 700;
          color: #4a538a;
        }
        .example {
          font-weight: 700;
          .func {
            color: #871ab3;
          }
          .param {
            background: #1e87b6;
            color: #fff;
            padding: 3px 5px;
            border-radius: 3px;
            margin: 0px 5px;
          }
        }
      }
    }
  }
  .conf-container {
    height: 400px;
    overflow: hidden;
    border: 1px solid #e9e9e9;
    border-radius: 6px;
    .titleT {
      padding: 10px 8px;
      text-align: left;
      font-weight: 700;
      color: #000;
      border-bottom: 1px solid #e9e9e9;
    }
    .content {
      height: 80%;
      overflow: auto;
      .item {
        display: flex;
        align-items: center;
        margin: 8px 0;
        padding: 0 8px;

        .name {
          color: #000;
          font-weight: 700;
        }
        .type {
          min-width: 50px;
          padding: 1px 5px;
          border-radius: 5px;
          color: #fff;
          margin-left: auto;
          font-weight: 700;
        }
      }
    }
  }
  .tinymce-box{
    ::v-deep.tox-editor-header{
      box-shadow:none
    }
  }
}
</style>
